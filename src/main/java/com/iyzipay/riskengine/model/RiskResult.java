package com.iyzipay.riskengine.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class RiskResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private String requestId;
    private String conversationId;
    private RiskDecision decision;
    private int totalScore;
    private List<HitDetail> hitDetails;
    private String appliedStrategyId;
    private String appliedStrategyName;
    private long executionTime;
    private long executionTimestamp;
    private String riskLevel;
    private String rejectionReason;
    private String challengeType;

    public RiskResult() {
        this.hitDetails = new ArrayList<HitDetail>();
        this.executionTimestamp = System.currentTimeMillis();
        this.decision = RiskDecision.APPROVE;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public RiskDecision getDecision() {
        return decision;
    }

    public void setDecision(RiskDecision decision) {
        this.decision = decision;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public void addScore(int score) {
        this.totalScore += score;
    }

    public List<HitDetail> getHitDetails() {
        return hitDetails;
    }

    public void setHitDetails(List<HitDetail> hitDetails) {
        this.hitDetails = hitDetails;
    }

    public void addHitDetail(HitDetail hitDetail) {
        this.hitDetails.add(hitDetail);
        this.totalScore += hitDetail.getScore();
    }

    public String getAppliedStrategyId() {
        return appliedStrategyId;
    }

    public void setAppliedStrategyId(String appliedStrategyId) {
        this.appliedStrategyId = appliedStrategyId;
    }

    public String getAppliedStrategyName() {
        return appliedStrategyName;
    }

    public void setAppliedStrategyName(String appliedStrategyName) {
        this.appliedStrategyName = appliedStrategyName;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }

    public long getExecutionTimestamp() {
        return executionTimestamp;
    }

    public void setExecutionTimestamp(long executionTimestamp) {
        this.executionTimestamp = executionTimestamp;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public String getChallengeType() {
        return challengeType;
    }

    public void setChallengeType(String challengeType) {
        this.challengeType = challengeType;
    }
}
