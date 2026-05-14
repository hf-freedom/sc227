package com.member.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

public class RechargeRequest {
    @NotBlank(message = "会员ID不能为空")
    private String memberId;
    
    @NotNull(message = "充值金额不能为空")
    private BigDecimal amount;
    
    private String description;

    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
