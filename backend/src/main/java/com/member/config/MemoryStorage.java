package com.member.config;

import com.member.entity.LevelUpgradeRule;
import com.member.entity.Member;
import com.member.entity.TransactionRecord;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MemoryStorage {
    public final Map<String, Member> memberMap = new ConcurrentHashMap<>();
    public final Map<String, TransactionRecord> transactionMap = new ConcurrentHashMap<>();
    public final Map<String, Set<String>> processedOrders = new ConcurrentHashMap<>();
    public final List<LevelUpgradeRule> levelRules = new ArrayList<>();

    public MemoryStorage() {
        initLevelRules();
    }

    private void initLevelRules() {
        LevelUpgradeRule rule1 = new LevelUpgradeRule();
        rule1.setLevel(1);
        rule1.setLevelName("普通会员");
        rule1.setThreshold(BigDecimal.ZERO);
        rule1.setRechargeGiftRate(new BigDecimal("0.05"));
        levelRules.add(rule1);

        LevelUpgradeRule rule2 = new LevelUpgradeRule();
        rule2.setLevel(2);
        rule2.setLevelName("银卡会员");
        rule2.setThreshold(new BigDecimal("1000"));
        rule2.setRechargeGiftRate(new BigDecimal("0.10"));
        levelRules.add(rule2);

        LevelUpgradeRule rule3 = new LevelUpgradeRule();
        rule3.setLevel(3);
        rule3.setLevelName("金卡会员");
        rule3.setThreshold(new BigDecimal("5000"));
        rule3.setRechargeGiftRate(new BigDecimal("0.15"));
        levelRules.add(rule3);

        LevelUpgradeRule rule4 = new LevelUpgradeRule();
        rule4.setLevel(4);
        rule4.setLevelName("钻石会员");
        rule4.setThreshold(new BigDecimal("10000"));
        rule4.setRechargeGiftRate(new BigDecimal("0.20"));
        levelRules.add(rule4);
    }
}
