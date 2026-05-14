package com.member.service;

import com.member.config.MemoryStorage;
import com.member.dto.*;
import com.member.entity.LevelUpgradeRule;
import com.member.entity.Member;
import com.member.entity.TransactionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MemberService {

    @Autowired
    private MemoryStorage storage;

    public Member createMember(CreateMemberRequest request) {
        Member member = new Member();
        member.setId(UUID.randomUUID().toString());
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        member.setLevel(1);
        member.setPrincipalBalance(BigDecimal.ZERO);
        member.setGiftBalance(BigDecimal.ZERO);
        member.setFrozenBalance(BigDecimal.ZERO);
        member.setTotalConsumeAmount(BigDecimal.ZERO);
        member.setCreateTime(LocalDateTime.now());
        member.setUpdateTime(LocalDateTime.now());
        storage.memberMap.put(member.getId(), member);
        return member;
    }

    public Member getMember(String memberId) {
        return storage.memberMap.get(memberId);
    }

    public List<Member> getAllMembers() {
        return new ArrayList<>(storage.memberMap.values());
    }

    public Map<String, Object> recharge(RechargeRequest request) {
        Member member = storage.memberMap.get(request.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        LevelUpgradeRule currentRule = getCurrentLevelRule(member.getLevel());
        BigDecimal giftAmount = request.getAmount().multiply(currentRule.getRechargeGiftRate());

        member.setPrincipalBalance(member.getPrincipalBalance().add(request.getAmount()));
        member.setGiftBalance(member.getGiftBalance().add(giftAmount));
        member.setUpdateTime(LocalDateTime.now());

        TransactionRecord record = createTransactionRecord(
                member.getId(), "RECHARGE", null,
                request.getAmount().add(giftAmount),
                request.getAmount(), giftAmount, BigDecimal.ZERO,
                request.getDescription() != null ? request.getDescription() : "充值"
        );

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("transaction", record);
        result.put("giftAmount", giftAmount);
        return result;
    }

    public Map<String, Object> consume(ConsumeRequest request) {
        Member member = storage.memberMap.get(request.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        Set<String> memberOrders = storage.processedOrders.computeIfAbsent(
                request.getMemberId(), k -> Collections.synchronizedSet(new HashSet<>())
        );

        if (memberOrders.contains(request.getOrderNo())) {
            throw new RuntimeException("订单已处理，请勿重复提交");
        }

        BigDecimal totalAvailable = member.getPrincipalBalance().add(member.getGiftBalance());
        if (totalAvailable.compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("余额不足");
        }

        BigDecimal giftDeduct = BigDecimal.ZERO;
        BigDecimal principalDeduct = BigDecimal.ZERO;

        if (member.getGiftBalance().compareTo(request.getAmount()) >= 0) {
            giftDeduct = request.getAmount();
        } else {
            giftDeduct = member.getGiftBalance();
            principalDeduct = request.getAmount().subtract(giftDeduct);
        }

        member.setGiftBalance(member.getGiftBalance().subtract(giftDeduct));
        member.setPrincipalBalance(member.getPrincipalBalance().subtract(principalDeduct));
        member.setTotalConsumeAmount(member.getTotalConsumeAmount().add(request.getAmount()));
        member.setUpdateTime(LocalDateTime.now());

        checkAndUpgradeLevel(member);

        memberOrders.add(request.getOrderNo());

        TransactionRecord record = createTransactionRecord(
                member.getId(), "CONSUME", request.getOrderNo(),
                request.getAmount(),
                principalDeduct, giftDeduct, BigDecimal.ZERO,
                request.getDescription() != null ? request.getDescription() : "消费"
        );

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("transaction", record);
        return result;
    }

    public Map<String, Object> refund(RefundRequest request) {
        Member member = storage.memberMap.get(request.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        BigDecimal refundableAmount = member.getPrincipalBalance();
        if (request.getAmount().compareTo(refundableAmount) > 0) {
            throw new RuntimeException("可退金额不足，赠送金额不可退还");
        }

        member.setPrincipalBalance(member.getPrincipalBalance().subtract(request.getAmount()));
        member.setUpdateTime(LocalDateTime.now());

        TransactionRecord record = createTransactionRecord(
                member.getId(), "REFUND", request.getOrderNo(),
                request.getAmount(),
                request.getAmount(), BigDecimal.ZERO, BigDecimal.ZERO,
                request.getDescription() != null ? request.getDescription() : "退款"
        );

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("transaction", record);
        return result;
    }

    public Map<String, Object> freeze(FreezeRequest request) {
        Member member = storage.memberMap.get(request.getMemberId());
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }

        BigDecimal totalAvailable = member.getPrincipalBalance().add(member.getGiftBalance());
        if (totalAvailable.compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("可冻结余额不足");
        }

        BigDecimal freezeFromGift = BigDecimal.ZERO;
        BigDecimal freezeFromPrincipal = BigDecimal.ZERO;

        if (member.getGiftBalance().compareTo(request.getAmount()) >= 0) {
            freezeFromGift = request.getAmount();
        } else {
            freezeFromGift = member.getGiftBalance();
            freezeFromPrincipal = request.getAmount().subtract(freezeFromGift);
        }

        member.setGiftBalance(member.getGiftBalance().subtract(freezeFromGift));
        member.setPrincipalBalance(member.getPrincipalBalance().subtract(freezeFromPrincipal));
        member.setFrozenBalance(member.getFrozenBalance().add(request.getAmount()));
        member.setUpdateTime(LocalDateTime.now());

        TransactionRecord record = createTransactionRecord(
                member.getId(), "FREEZE", null,
                request.getAmount(),
                freezeFromPrincipal, freezeFromGift, request.getAmount(),
                request.getDescription() != null ? request.getDescription() : "冻结余额"
        );

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("transaction", record);
        return result;
    }

    public List<TransactionRecord> getTransactionRecords(String memberId) {
        return storage.transactionMap.values().stream()
                .filter(r -> r.getMemberId().equals(memberId))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
    }

    public List<TransactionRecord> getAllTransactionRecords() {
        return storage.transactionMap.values().stream()
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();

        BigDecimal totalRecharge = BigDecimal.ZERO;
        BigDecimal totalConsume = BigDecimal.ZERO;
        BigDecimal totalRefund = BigDecimal.ZERO;
        Map<Integer, Long> levelDistribution = new HashMap<>();

        for (LevelUpgradeRule rule : storage.levelRules) {
            levelDistribution.put(rule.getLevel(), 0L);
        }

        for (Member member : storage.memberMap.values()) {
            levelDistribution.merge(member.getLevel(), 1L, Long::sum);
        }

        for (TransactionRecord record : storage.transactionMap.values()) {
            switch (record.getTransactionType()) {
                case "RECHARGE":
                    totalRecharge = totalRecharge.add(record.getPrincipalAmount());
                    break;
                case "CONSUME":
                    totalConsume = totalConsume.add(record.getAmount());
                    break;
                case "REFUND":
                    totalRefund = totalRefund.add(record.getAmount());
                    break;
            }
        }

        stats.put("totalRecharge", totalRecharge);
        stats.put("totalConsume", totalConsume);
        stats.put("totalRefund", totalRefund);
        stats.put("memberCount", storage.memberMap.size());
        stats.put("levelDistribution", levelDistribution);
        stats.put("levelRules", storage.levelRules);

        return stats;
    }

    private LevelUpgradeRule getCurrentLevelRule(Integer level) {
        return storage.levelRules.stream()
                .filter(r -> r.getLevel().equals(level))
                .findFirst()
                .orElse(storage.levelRules.get(0));
    }

    private void checkAndUpgradeLevel(Member member) {
        for (LevelUpgradeRule rule : storage.levelRules) {
            if (member.getTotalConsumeAmount().compareTo(rule.getThreshold()) >= 0
                    && rule.getLevel() > member.getLevel()) {
                member.setLevel(rule.getLevel());
            }
        }
    }

    private TransactionRecord createTransactionRecord(
            String memberId, String type, String orderNo,
            BigDecimal amount, BigDecimal principalAmount,
            BigDecimal giftAmount, BigDecimal frozenAmount, String description) {
        TransactionRecord record = new TransactionRecord();
        record.setId(UUID.randomUUID().toString());
        record.setMemberId(memberId);
        record.setTransactionType(type);
        record.setOrderNo(orderNo);
        record.setAmount(amount);
        record.setPrincipalAmount(principalAmount);
        record.setGiftAmount(giftAmount);
        record.setFrozenAmount(frozenAmount);
        record.setDescription(description);
        record.setCreateTime(LocalDateTime.now());
        storage.transactionMap.put(record.getId(), record);
        return record;
    }
}
