package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

public class DeviceRiskRule extends AbstractRiskRule {
    private static final long serialVersionUID = 1L;

    private int minDeviceScore;
    private int maxDeviceScore;

    public DeviceRiskRule() {
        super();
        this.ruleType = "DEVICE";
    }

    public DeviceRiskRule(String id, String name, int score, int minDeviceScore, int maxDeviceScore) {
        super(id, name, score);
        this.ruleType = "DEVICE";
        this.minDeviceScore = minDeviceScore;
        this.maxDeviceScore = maxDeviceScore;
    }

    @Override
    public HitDetail evaluate(RiskContext context) {
        if (!enabled || context.getDeviceFingerprint() == null) {
            return null;
        }

        int deviceScore = context.getDeviceFingerprint().getRiskScore();
        boolean hit = false;
        StringBuilder desc = new StringBuilder();

        if (deviceScore >= maxDeviceScore) {
            hit = true;
            desc.append("设备风险评分过高: ").append(deviceScore);
        }

        if (hit) {
            HitDetail hitDetail = createHitDetail(context, desc.toString());
            hitDetail.addHitData("deviceScore", deviceScore);
            hitDetail.addHitData("deviceId", context.getDeviceFingerprint().getDeviceId());
            hitDetail.addHitData("ipAddress", context.getDeviceFingerprint().getIpAddress());
            hitDetail.addHitData("minDeviceScore", minDeviceScore);
            hitDetail.addHitData("maxDeviceScore", maxDeviceScore);
            return hitDetail;
        }

        return null;
    }

    public int getMinDeviceScore() {
        return minDeviceScore;
    }

    public void setMinDeviceScore(int minDeviceScore) {
        this.minDeviceScore = minDeviceScore;
    }

    public int getMaxDeviceScore() {
        return maxDeviceScore;
    }

    public void setMaxDeviceScore(int maxDeviceScore) {
        this.maxDeviceScore = maxDeviceScore;
    }
}
