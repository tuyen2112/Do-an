package com.greenacademy.doan.model.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DiscountCodeCheckResponse {
    private String code;
    private BigDecimal discountPercent;
    private BigDecimal minOrderAmount;
    private LocalDate endDate;
    private int maxUses;
    private int usedCount;
    private boolean isActive;
    private double amount; // Số tiền giảm

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public BigDecimal getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(BigDecimal discountPercent) { this.discountPercent = discountPercent; }
    public BigDecimal getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(BigDecimal minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getMaxUses() { return maxUses; }
    public void setMaxUses(int maxUses) { this.maxUses = maxUses; }
    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
}
