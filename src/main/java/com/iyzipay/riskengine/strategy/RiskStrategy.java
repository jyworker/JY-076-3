package com.iyzipay.riskengine.strategy;

import com.iyzipay.riskengine.model.RiskDecision;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RiskStrategy implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;
    private boolean enabled;
    private int priority;
    private String scene;
    private List<String> ruleIds;
    private boolean listCheckEnabled;
    private boolean deviceScoreEnabled;
    private int approveThreshold;
    private int reviewThreshold;
    private int rejectThreshold;
    private RiskDecision defaultDecision;
    private long createTime;
    private long updateTime;
    private String version;

    public RiskStrategy() {
        this.ruleIds = new ArrayList<String>();
        this.listCheckEnabled = true;
        this.deviceScoreEnabled = true;
        this.approveThreshold = 30;
        this.reviewThreshold = 60;
        this.rejectThreshold = 80;
        this.defaultDecision = RiskDecision.APPROVE;
        this.createTime = System.currentTimeMillis();
        this.updateTime = System.currentTimeMillis();
    }

    public RiskDecision calculateDecision(int totalScore) {
        if (totalScore >= rejectThreshold) {
            return RiskDecision.REJECT;
        }
        if (totalScore >= reviewThreshold) {
            return RiskDecision.REVIEW;
        }
        if (totalScore >= approveThreshold) {
            return RiskDecision.CHALLENGE;
        }
        return defaultDecision;
    }

    public String calculateRiskLevel(int totalScore) {
        if (totalScore >= rejectThreshold) {
            return "HIGH";
        }
        if (totalScore >= reviewThreshold) {
            return "MEDIUM";
        }
        if (totalScore >= approveThreshold) {
            return "LOW";
        }
        return "VERY_LOW";
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public String getScene() {
        return scene;
    }

    public void setScene(String scene) {
        this.scene = scene;
    }

    public List<String> getRuleIds() {
        return ruleIds;
    }

    public void setRuleIds(List<String> ruleIds) {
        this.ruleIds = ruleIds;
    }

    public void addRuleId(String ruleId) {
        if (!this.ruleIds.contains(ruleId)) {
            this.ruleIds.add(ruleId);
        }
    }

    public void removeRuleId(String ruleId) {
        this.ruleIds.remove(ruleId);
    }

    public boolean isListCheckEnabled() {
        return listCheckEnabled;
    }

    public void setListCheckEnabled(boolean listCheckEnabled) {
        this.listCheckEnabled = listCheckEnabled;
    }

    public boolean isDeviceScoreEnabled() {
        return deviceScoreEnabled;
    }

    public void setDeviceScoreEnabled(boolean deviceScoreEnabled) {
        this.deviceScoreEnabled = deviceScoreEnabled;
    }

    public int getApproveThreshold() {
        return approveThreshold;
    }

    public void setApproveThreshold(int approveThreshold) {
        this.approveThreshold = approveThreshold;
    }

    public int getReviewThreshold() {
        return reviewThreshold;
    }

    public void setReviewThreshold(int reviewThreshold) {
        this.reviewThreshold = reviewThreshold;
    }

    public int getRejectThreshold() {
        return rejectThreshold;
    }

    public void setRejectThreshold(int rejectThreshold) {
        this.rejectThreshold = rejectThreshold;
    }

    public RiskDecision getDefaultDecision() {
        return defaultDecision;
    }

    public void setDefaultDecision(RiskDecision defaultDecision) {
        this.defaultDecision = defaultDecision;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
