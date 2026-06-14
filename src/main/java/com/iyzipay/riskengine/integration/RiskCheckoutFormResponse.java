package com.iyzipay.riskengine.integration;

import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.riskengine.model.RiskResult;

public class RiskCheckoutFormResponse {
    private CheckoutFormInitialize checkoutFormInitialize;
    private RiskResult riskResult;
    private boolean riskBlocked;
    private String riskBlockReason;

    public RiskCheckoutFormResponse() {
    }

    public RiskCheckoutFormResponse(CheckoutFormInitialize checkoutFormInitialize, RiskResult riskResult) {
        this.checkoutFormInitialize = checkoutFormInitialize;
        this.riskResult = riskResult;
        this.riskBlocked = false;
    }

    public CheckoutFormInitialize getCheckoutFormInitialize() {
        return checkoutFormInitialize;
    }

    public void setCheckoutFormInitialize(CheckoutFormInitialize checkoutFormInitialize) {
        this.checkoutFormInitialize = checkoutFormInitialize;
    }

    public RiskResult getRiskResult() {
        return riskResult;
    }

    public void setRiskResult(RiskResult riskResult) {
        this.riskResult = riskResult;
    }

    public boolean isRiskBlocked() {
        return riskBlocked;
    }

    public void setRiskBlocked(boolean riskBlocked) {
        this.riskBlocked = riskBlocked;
    }

    public String getRiskBlockReason() {
        return riskBlockReason;
    }

    public void setRiskBlockReason(String riskBlockReason) {
        this.riskBlockReason = riskBlockReason;
    }

    public boolean isSuccess() {
        return !riskBlocked && checkoutFormInitialize != null
                && "success".equals(checkoutFormInitialize.getStatus());
    }
}
