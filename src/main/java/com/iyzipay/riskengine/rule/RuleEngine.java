package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

import java.util.ArrayList;
import java.util.List;

public class RuleEngine {
    private final RuleRepository ruleRepository;
    private boolean shortCircuitEnabled;
    private int shortCircuitScore;

    public RuleEngine(RuleRepository ruleRepository) {
        this.ruleRepository = ruleRepository;
        this.shortCircuitEnabled = false;
        this.shortCircuitScore = 100;
    }

    public List<HitDetail> evaluate(RiskContext context) {
        List<HitDetail> results = new ArrayList<HitDetail>();
        List<RiskRule> rules = ruleRepository.getEnabledRules();
        int totalScore = 0;

        for (RiskRule rule : rules) {
            try {
                HitDetail hit = rule.evaluate(context);
                if (hit != null) {
                    results.add(hit);
                    totalScore += hit.getScore();

                    if (shortCircuitEnabled && totalScore >= shortCircuitScore) {
                        break;
                    }
                }
            } catch (Exception e) {
            }
        }

        return results;
    }

    public List<HitDetail> evaluateByType(RiskContext context, String ruleType) {
        List<HitDetail> results = new ArrayList<HitDetail>();
        List<RiskRule> rules = ruleRepository.getRulesByType(ruleType);
        int totalScore = 0;

        for (RiskRule rule : rules) {
            if (!rule.isEnabled()) {
                continue;
            }
            try {
                HitDetail hit = rule.evaluate(context);
                if (hit != null) {
                    results.add(hit);
                    totalScore += hit.getScore();

                    if (shortCircuitEnabled && totalScore >= shortCircuitScore) {
                        break;
                    }
                }
            } catch (Exception e) {
            }
        }

        return results;
    }

    public HitDetail evaluateRule(RiskContext context, String ruleId) {
        RiskRule rule = ruleRepository.getRule(ruleId);
        if (rule == null || !rule.isEnabled()) {
            return null;
        }
        try {
            return rule.evaluate(context);
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isShortCircuitEnabled() {
        return shortCircuitEnabled;
    }

    public void setShortCircuitEnabled(boolean shortCircuitEnabled) {
        this.shortCircuitEnabled = shortCircuitEnabled;
    }

    public int getShortCircuitScore() {
        return shortCircuitScore;
    }

    public void setShortCircuitScore(int shortCircuitScore) {
        this.shortCircuitScore = shortCircuitScore;
    }

    public RuleRepository getRuleRepository() {
        return ruleRepository;
    }
}
