package com.member.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Member {
    private String id;
    private String name;
    private String phone;
    private Integer level;
    private BigDecimal principalBalance;
    private BigDecimal giftBalance;
    private BigDecimal frozenBalance;
    private BigDecimal totalConsumeAmount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public BigDecimal getPrincipalBalance() { return principalBalance; }
    public void setPrincipalBalance(BigDecimal principalBalance) { this.principalBalance = principalBalance; }
    public BigDecimal getGiftBalance() { return giftBalance; }
    public void setGiftBalance(BigDecimal giftBalance) { this.giftBalance = giftBalance; }
    public BigDecimal getFrozenBalance() { return frozenBalance; }
    public void setFrozenBalance(BigDecimal frozenBalance) { this.frozenBalance = frozenBalance; }
    public BigDecimal getTotalConsumeAmount() { return totalConsumeAmount; }
    public void setTotalConsumeAmount(BigDecimal totalConsumeAmount) { this.totalConsumeAmount = totalConsumeAmount; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
