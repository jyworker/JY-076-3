package com.iyzipay.riskengine.integration;

import com.iyzipay.Options;
import com.iyzipay.model.ThreedsInitialize;
import com.iyzipay.request.CreatePaymentRequest;
import com.iyzipay.riskengine.RiskEngine;
import com.iyzipay.riskengine.model.DeviceFingerprint;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskDecision;
import com.iyzipay.riskengine.model.RiskResult;

public class ThreedsInitializeRiskDecorator {
    private final RiskEngine riskEngine;
    private boolean riskCheckEnabled;
    private boolean blockOnReject;

    public ThreedsInitializeRiskDecorator(RiskEngine riskEngine) {
        this.riskEngine = riskEngine;
        this.riskCheckEnabled = true;
        this.blockOnReject = true;
    }

    public RiskThreedsResponse createWithRiskCheck(CreatePaymentRequest request, Options options) {
        return createWithRiskCheck(request, options, null);
    }

    public RiskThreedsResponse createWithRiskCheck(CreatePaymentRequest request,
                                                    Options options, DeviceFingerprint deviceFingerprint) {
        RiskThreedsResponse response = new RiskThreedsResponse();

        if (!riskCheckEnabled) {
            ThreedsInitialize threeds = ThreedsInitialize.create(request, options);
            response.setThreedsInitialize(threeds);
            return response;
        }

        RiskContext context = RiskContextBuilder.fromPaymentRequest(request);
        if (deviceFingerprint != null) {
            RiskContextBuilder.withDeviceFingerprint(context, deviceFingerprint);
        }

        RiskResult riskResult = riskEngine.evaluate(context);
        response.setRiskResult(riskResult);

        if (blockOnReject && riskResult.getDecision() == RiskDecision.REJECT) {
            response.setRiskBlocked(true);
            response.setRiskBlockReason(riskResult.getRejectionReason());
            ThreedsInitialize rejectedResponse = new ThreedsInitialize();
            rejectedResponse.setStatus("failure");
            rejectedResponse.setErrorCode("RISK_REJECTED");
            rejectedResponse.setErrorMessage("交易被风控系统拦截: " + riskResult.getRejectionReason());
            rejectedResponse.setConversationId(request.getConversationId());
            rejectedResponse.setSystemTime(System.currentTimeMillis());
            response.setThreedsInitialize(rejectedResponse);
            return response;
        }

        ThreedsInitialize threeds = ThreedsInitialize.create(request, options);
        response.setThreedsInitialize(threeds);

        return response;
    }

    public RiskResult preEvaluateRisk(CreatePaymentRequest request) {
        return preEvaluateRisk(request, null);
    }

    public RiskResult preEvaluateRisk(CreatePaymentRequest request, DeviceFingerprint deviceFingerprint) {
        RiskContext context = RiskContextBuilder.fromPaymentRequest(request);
        if (deviceFingerprint != null) {
            RiskContextBuilder.withDeviceFingerprint(context, deviceFingerprint);
        }
        return riskEngine.evaluate(context);
    }

    public boolean isRiskCheckEnabled() {
        return riskCheckEnabled;
    }

    public void setRiskCheckEnabled(boolean riskCheckEnabled) {
        this.riskCheckEnabled = riskCheckEnabled;
    }

    public boolean isBlockOnReject() {
        return blockOnReject;
    }

    public void setBlockOnReject(boolean blockOnReject) {
        this.blockOnReject = blockOnReject;
    }

    public RiskEngine getRiskEngine() {
        return riskEngine;
    }
}
