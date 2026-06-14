package com.iyzipay.riskengine.integration;

import com.iyzipay.model.ThreedsInitialize;
import com.iyzipay.riskengine.model.RiskResult;

public class RiskThreedsResponse {
    private ThreedsInitialize threedsInitialize;
    private RiskResult riskResult;
    private boolean riskBlocked;
    private String riskBlockReason;

    public RiskThreedsResponse() {
    }

    public RiskThreedsResponse(ThreedsInitialize threedsInitialize, RiskResult riskResult) {
        this.threedsInitialize = threedsInitialize;
        this.riskResult = riskResult;
        this.riskBlocked = false;
    }

    public ThreedsInitialize getThreedsInitialize() {
        return threedsInitialize;
    }

    public void setThreedsInitialize(ThreedsInitialize threedsInitialize) {
        this.threedsInitialize = threedsInitialize;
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
        return !riskBlocked && threedsInitialize != null
                && "success".equals(threedsInitialize.getStatus());
    }
}
