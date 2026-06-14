package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

import java.math.BigDecimal;

public class AmountThresholdRule extends AbstractRiskRule {
    private static final long serialVersionUID = 1L;

    private BigDecimal minAmount;
    private BigDecimal maxAmount;
    private String currency;

    public AmountThresholdRule() {
        super();
        this.ruleType = "AMOUNT";
    }

    public AmountThresholdRule(String id, String name, int score, BigDecimal minAmount, BigDecimal maxAmount) {
        super(id, name, score);
        this.ruleType = "AMOUNT";
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
    }

    @Override
    public HitDetail evaluate(RiskContext context) {
        if (!enabled || context.getAmount() == null) {
            return null;
        }

        BigDecimal amount = context.getAmount();
        boolean hit = false;
        StringBuilder desc = new StringBuilder();

        if (minAmount != null && amount.compareTo(minAmount) < 0) {
            hit = true;
            desc.append("金额低于最小值").append(minAmount);
        }

        if (maxAmount != null && amount.compareTo(maxAmount) > 0) {
            hit = true;
            if (desc.length() > 0) {
                desc.append("，");
            }
            desc.append("金额高于最大值").append(maxAmount);
        }

        if (currency != null && !currency.equals(context.getCurrency())) {
            return null;
        }

        if (hit) {
            HitDetail hitDetail = createHitDetail(context, desc.toString());
            hitDetail.addHitData("amount", amount);
            hitDetail.addHitData("minAmount", minAmount);
            hitDetail.addHitData("maxAmount", maxAmount);
            return hitDetail;
        }

        return null;
    }

    public BigDecimal getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(BigDecimal minAmount) {
        this.minAmount = minAmount;
    }

    public BigDecimal getMaxAmount() {
        return maxAmount;
    }

    public void setMaxAmount(BigDecimal maxAmount) {
        this.maxAmount = maxAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
