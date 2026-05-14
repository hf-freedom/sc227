package com.member.controller;

import com.member.common.Result;
import com.member.dto.*;
import com.member.entity.Member;
import com.member.entity.TransactionRecord;
import com.member.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/member")
@CrossOrigin(origins = "*")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @PostMapping("/create")
    public Result<Member> createMember(@Valid @RequestBody CreateMemberRequest request) {
        return Result.success(memberService.createMember(request));
    }

    @GetMapping("/{memberId}")
    public Result<Member> getMember(@PathVariable String memberId) {
        return Result.success(memberService.getMember(memberId));
    }

    @GetMapping("/list")
    public Result<List<Member>> getAllMembers() {
        return Result.success(memberService.getAllMembers());
    }

    @PostMapping("/recharge")
    public Result<Map<String, Object>> recharge(@Valid @RequestBody RechargeRequest request) {
        try {
            return Result.success(memberService.recharge(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/consume")
    public Result<Map<String, Object>> consume(@Valid @RequestBody ConsumeRequest request) {
        try {
            return Result.success(memberService.consume(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/refund")
    public Result<Map<String, Object>> refund(@Valid @RequestBody RefundRequest request) {
        try {
            return Result.success(memberService.refund(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/freeze")
    public Result<Map<String, Object>> freeze(@Valid @RequestBody FreezeRequest request) {
        try {
            return Result.success(memberService.freeze(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{memberId}/transactions")
    public Result<List<TransactionRecord>> getTransactions(@PathVariable String memberId) {
        return Result.success(memberService.getTransactionRecords(memberId));
    }

    @GetMapping("/transactions/all")
    public Result<List<TransactionRecord>> getAllTransactions() {
        return Result.success(memberService.getAllTransactionRecords());
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        return Result.success(memberService.getStatistics());
    }
}
