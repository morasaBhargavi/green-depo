package com.example.demo.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false, length = 16)
    private String discountType;

    @Column(nullable = false)
    private Double discountValue;

    @Column(nullable = false)
    private Double minOrderAmount = 0.0;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validUntil;

    @Column(nullable = false)
    private Integer usageLimit = 0;

    @Column(nullable = false)
    private Integer timesUsed = 0;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(length = 255)
    private String description;

    public Coupon() {}

    public boolean isCurrentlyUsable() {
        if (!Boolean.TRUE.equals(active)) return false;
        LocalDate today = LocalDate.now();
        if (today.isBefore(validFrom) || today.isAfter(validUntil)) return false;
        if (usageLimit > 0 && timesUsed >= usageLimit) return false;
        return true;
    }

    public double computeDiscount(double orderAmount) {
        if (orderAmount < minOrderAmount) return 0.0;
        if ("PERCENT".equalsIgnoreCase(discountType)) {
            return Math.round(orderAmount * (discountValue / 100.0) * 100.0) / 100.0;
        }
        return Math.min(discountValue, orderAmount);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }
    public Double getDiscountValue() { return discountValue; }
    public void setDiscountValue(Double discountValue) { this.discountValue = discountValue; }
    public Double getMinOrderAmount() { return minOrderAmount; }
    public void setMinOrderAmount(Double minOrderAmount) { this.minOrderAmount = minOrderAmount; }
    public LocalDate getValidFrom() { return validFrom; }
    public void setValidFrom(LocalDate validFrom) { this.validFrom = validFrom; }
    public LocalDate getValidUntil() { return validUntil; }
    public void setValidUntil(LocalDate validUntil) { this.validUntil = validUntil; }
    public Integer getUsageLimit() { return usageLimit; }
    public void setUsageLimit(Integer usageLimit) { this.usageLimit = usageLimit; }
    public Integer getTimesUsed() { return timesUsed; }
    public void setTimesUsed(Integer timesUsed) { this.timesUsed = timesUsed; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
