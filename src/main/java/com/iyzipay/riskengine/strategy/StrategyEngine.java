package com.iyzipay.riskengine.strategy;

import com.iyzipay.riskengine.list.ListManager;
import com.iyzipay.riskengine.model.DeviceFingerprint;
import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.rule.RiskRule;
import com.iyzipay.riskengine.rule.RuleEngine;

import java.util.List;

public class StrategyEngine {
    private final StrategyRepository strategyRepository;
    private final RuleEngine ruleEngine;
    private final ListManager listManager;
    private com.iyzipay.riskengine.score.DeviceFingerprintScorer deviceScorer;

    public StrategyEngine(StrategyRepository strategyRepository, RuleEngine ruleEngine, ListManager listManager) {
        this.strategyRepository = strategyRepository;
        this.ruleEngine = ruleEngine;
        this.listManager = listManager;
    }

    public StrategyEngine(StrategyRepository strategyRepository, RuleEngine ruleEngine,
                          ListManager listManager, com.iyzipay.riskengine.score.DeviceFingerprintScorer deviceScorer) {
        this.strategyRepository = strategyRepository;
        this.ruleEngine = ruleEngine;
        this.listManager = listManager;
        this.deviceScorer = deviceScorer;
    }

    public RiskResult execute(RiskContext context) {
        RiskStrategy strategy = selectStrategy(context);
        return executeStrategy(context, strategy);
    }

    public RiskResult executeStrategy(RiskContext context, String strategyId) {
        RiskStrategy strategy = strategyRepository.getStrategy(strategyId);
        if (strategy == null) {
            strategy = strategyRepository.getDefaultStrategy();
        }
        return executeStrategy(context, strategy);
    }

    public RiskResult executeStrategy(RiskContext context, RiskStrategy strategy) {
        long startTime = System.currentTimeMillis();
        RiskResult result = new RiskResult();
        result.setRequestId(context.getRequestId());
        result.setConversationId(context.getConversationId());
        result.setAppliedStrategyId(strategy.getId());
        result.setAppliedStrategyName(strategy.getName());

        int totalScore = 0;

        if (strategy.isListCheckEnabled() && listManager != null) {
            List<HitDetail> listHits = listManager.checkLists(context);
            for (HitDetail hit : listHits) {
                hit.setStrategyId(strategy.getId());
                hit.setStrategyName(strategy.getName());
                result.addHitDetail(hit);
                totalScore += hit.getScore();
            }
        }

        if (strategy.isDeviceScoreEnabled() && deviceScorer != null && context.getDeviceFingerprint() != null) {
            DeviceFingerprint fingerprint = context.getDeviceFingerprint();
            int deviceScore = deviceScorer.calculateScore(fingerprint);
            fingerprint.setRiskScore(deviceScore);

            if (deviceScore > 0) {
                HitDetail deviceHit = new HitDetail();
                deviceHit.setRuleId("device_fingerprint_score");
                deviceHit.setRuleName("设备指纹评分");
                deviceHit.setRuleType("DEVICE_SCORE");
                deviceHit.setStrategyId(strategy.getId());
                deviceHit.setStrategyName(strategy.getName());
                deviceHit.setScore(deviceScore);
                deviceHit.setDescription("设备风险评分: " + deviceScore);
                deviceHit.addHitData("deviceId", fingerprint.getDeviceId());
                deviceHit.addHitData("ipAddress", fingerprint.getIpAddress());
                deviceHit.addHitData("deviceScore", deviceScore);
                result.addHitDetail(deviceHit);
                totalScore += deviceScore;
            }
        }

        if (strategy.getRuleIds() != null && !strategy.getRuleIds().isEmpty()) {
            for (String ruleId : strategy.getRuleIds()) {
                HitDetail hit = ruleEngine.evaluateRule(context, ruleId);
                if (hit != null) {
                    hit.setStrategyId(strategy.getId());
                    hit.setStrategyName(strategy.getName());
                    result.addHitDetail(hit);
                    totalScore += hit.getScore();
                }
            }
        }

        result.setTotalScore(totalScore);
        result.setDecision(strategy.calculateDecision(totalScore));
        result.setRiskLevel(strategy.calculateRiskLevel(totalScore));
        result.setExecutionTime(System.currentTimeMillis() - startTime);

        if (result.getDecision() == com.iyzipay.riskengine.model.RiskDecision.REJECT) {
            result.setRejectionReason(buildRejectionReason(result));
        }

        return result;
    }

    private RiskStrategy selectStrategy(RiskContext context) {
        String scene = context.getPaymentScene();
        if (scene != null) {
            RiskStrategy strategy = strategyRepository.getStrategyForScene(scene);
            if (strategy != null) {
                return strategy;
            }
        }
        return strategyRepository.getDefaultStrategy();
    }

    private String buildRejectionReason(RiskResult result) {
        StringBuilder sb = new StringBuilder();
        for (HitDetail hit : result.getHitDetails()) {
            if (hit.getScore() > 0) {
                if (sb.length() > 0) {
                    sb.append("; ");
                }
                sb.append(hit.getDescription());
            }
        }
        return sb.toString();
    }

    public void setDeviceScorer(com.iyzipay.riskengine.score.DeviceFingerprintScorer deviceScorer) {
        this.deviceScorer = deviceScorer;
    }

    public StrategyRepository getStrategyRepository() {
        return strategyRepository;
    }

    public RuleEngine getRuleEngine() {
        return ruleEngine;
    }

    public ListManager getListManager() {
        return listManager;
    }
}
