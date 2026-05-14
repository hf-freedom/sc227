package com.member.entity;

import java.math.BigDecimal;

public class LevelUpgradeRule {
    private Integer level;
    private String levelName;
    private BigDecimal threshold;
    private BigDecimal rechargeGiftRate;

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }
    public BigDecimal getThreshold() { return threshold; }
    public void setThreshold(BigDecimal threshold) { this.threshold = threshold; }
    public BigDecimal getRechargeGiftRate() { return rechargeGiftRate; }
    public void setRechargeGiftRate(BigDecimal rechargeGiftRate) { this.rechargeGiftRate = rechargeGiftRate; }
}
