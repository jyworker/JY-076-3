package com.iyzipay.riskengine.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class HitDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    private String ruleId;
    private String ruleName;
    private String ruleType;
    private String strategyId;
    private String strategyName;
    private int score;
    private String description;
    private Map<String, Object> hitData;
    private long hitTime;

    public HitDetail() {
        this.hitTime = System.currentTimeMillis();
        this.hitData = new HashMap<String, Object>();
    }

    public HitDetail(String ruleId, String ruleName, int score, String description) {
        this();
        this.ruleId = ruleId;
        this.ruleName = ruleName;
        this.score = score;
        this.description = description;
    }

    public String getRuleId() {
        return ruleId;
    }

    public void setRuleId(String ruleId) {
        this.ruleId = ruleId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    public String getStrategyId() {
        return strategyId;
    }

    public void setStrategyId(String strategyId) {
        this.strategyId = strategyId;
    }

    public String getStrategyName() {
        return strategyName;
    }

    public void setStrategyName(String strategyName) {
        this.strategyName = strategyName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Map<String, Object> getHitData() {
        return hitData;
    }

    public void setHitData(Map<String, Object> hitData) {
        this.hitData = hitData;
    }

    public void addHitData(String key, Object value) {
        this.hitData.put(key, value);
    }

    public long getHitTime() {
        return hitTime;
    }

    public void setHitTime(long hitTime) {
        this.hitTime = hitTime;
    }
}
