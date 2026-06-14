package com.iyzipay.riskengine.integration;

import com.iyzipay.Options;
import com.iyzipay.model.CheckoutFormInitialize;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.riskengine.RiskEngine;
import com.iyzipay.riskengine.model.DeviceFingerprint;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskDecision;
import com.iyzipay.riskengine.model.RiskResult;

public class CheckoutFormRiskDecorator {
    private final RiskEngine riskEngine;
    private boolean riskCheckEnabled;
    private boolean blockOnReject;

    public CheckoutFormRiskDecorator(RiskEngine riskEngine) {
        this.riskEngine = riskEngine;
        this.riskCheckEnabled = true;
        this.blockOnReject = true;
    }

    public RiskCheckoutFormResponse createWithRiskCheck(CreateCheckoutFormInitializeRequest request, Options options) {
        return createWithRiskCheck(request, options, null);
    }

    public RiskCheckoutFormResponse createWithRiskCheck(CreateCheckoutFormInitializeRequest request,
                                                         Options options, DeviceFingerprint deviceFingerprint) {
        RiskCheckoutFormResponse response = new RiskCheckoutFormResponse();

        if (!riskCheckEnabled) {
            CheckoutFormInitialize checkoutForm = CheckoutFormInitialize.create(request, options);
            response.setCheckoutFormInitialize(checkoutForm);
            return response;
        }

        RiskContext context = RiskContextBuilder.fromCheckoutFormRequest(request);
        if (deviceFingerprint != null) {
            RiskContextBuilder.withDeviceFingerprint(context, deviceFingerprint);
        }

        RiskResult riskResult = riskEngine.evaluate(context);
        response.setRiskResult(riskResult);

        if (blockOnReject && riskResult.getDecision() == RiskDecision.REJECT) {
            response.setRiskBlocked(true);
            response.setRiskBlockReason(riskResult.getRejectionReason());
            CheckoutFormInitialize rejectedResponse = new CheckoutFormInitialize();
            rejectedResponse.setStatus("failure");
            rejectedResponse.setErrorCode("RISK_REJECTED");
            rejectedResponse.setErrorMessage("交易被风控系统拦截: " + riskResult.getRejectionReason());
            rejectedResponse.setConversationId(request.getConversationId());
            rejectedResponse.setSystemTime(System.currentTimeMillis());
            response.setCheckoutFormInitialize(rejectedResponse);
            return response;
        }

        if (riskResult.getDecision() == RiskDecision.REVIEW
                || riskResult.getDecision() == RiskDecision.CHALLENGE) {
            if (request.getForceThreeDS() == null || request.getForceThreeDS() == 0) {
                request.setForceThreeDS(1);
            }
        }

        CheckoutFormInitialize checkoutForm = CheckoutFormInitialize.create(request, options);
        response.setCheckoutFormInitialize(checkoutForm);

        return response;
    }

    public RiskResult preEvaluateRisk(CreateCheckoutFormInitializeRequest request) {
        return preEvaluateRisk(request, null);
    }

    public RiskResult preEvaluateRisk(CreateCheckoutFormInitializeRequest request, DeviceFingerprint deviceFingerprint) {
        RiskContext context = RiskContextBuilder.fromCheckoutFormRequest(request);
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
