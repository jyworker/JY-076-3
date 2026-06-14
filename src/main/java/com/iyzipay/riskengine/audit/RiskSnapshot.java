package com.iyzipay.riskengine.audit;

import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.strategy.RiskStrategy;

import java.io.Serializable;
import java.util.Map;

public class RiskSnapshot implements Serializable {
    private static final long serialVersionUID = 1L;

    private String snapshotId;
    private String requestId;
    private String conversationId;
    private RiskContext context;
    private RiskResult result;
    private RiskStrategy appliedStrategy;
    private Map<String, Object> ruleVersions;
    private Map<String, Object> listVersions;
    private long strategyVersion;
    private long createTime;
    private String nodeId;
    private String engineVersion;
    private long executionTime;
    private String snapshotHash;

    public RiskSnapshot() {
        this.createTime = System.currentTimeMillis();
    }

    public String getSnapshotId() {
        return snapshotId;
    }

    public void setSnapshotId(String snapshotId) {
        this.snapshotId = snapshotId;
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

    public RiskContext getContext() {
        return context;
    }

    public void setContext(RiskContext context) {
        this.context = context;
    }

    public RiskResult getResult() {
        return result;
    }

    public void setResult(RiskResult result) {
        this.result = result;
    }

    public RiskStrategy getAppliedStrategy() {
        return appliedStrategy;
    }

    public void setAppliedStrategy(RiskStrategy appliedStrategy) {
        this.appliedStrategy = appliedStrategy;
    }

    public Map<String, Object> getRuleVersions() {
        return ruleVersions;
    }

    public void setRuleVersions(Map<String, Object> ruleVersions) {
        this.ruleVersions = ruleVersions;
    }

    public Map<String, Object> getListVersions() {
        return listVersions;
    }

    public void setListVersions(Map<String, Object> listVersions) {
        this.listVersions = listVersions;
    }

    public long getStrategyVersion() {
        return strategyVersion;
    }

    public void setStrategyVersion(long strategyVersion) {
        this.strategyVersion = strategyVersion;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getEngineVersion() {
        return engineVersion;
    }

    public void setEngineVersion(String engineVersion) {
        this.engineVersion = engineVersion;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }

    public String getSnapshotHash() {
        return snapshotHash;
    }

    public void setSnapshotHash(String snapshotHash) {
        this.snapshotHash = snapshotHash;
    }
}
