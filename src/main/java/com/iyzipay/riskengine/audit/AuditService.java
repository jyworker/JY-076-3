package com.iyzipay.riskengine.audit;

import com.iyzipay.riskengine.list.ListRepository;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.rule.RuleRepository;
import com.iyzipay.riskengine.strategy.RiskStrategy;
import com.iyzipay.riskengine.strategy.StrategyRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AuditService {
    private final SnapshotStore snapshotStore;
    private final RuleRepository ruleRepository;
    private final ListRepository listRepository;
    private final StrategyRepository strategyRepository;
    private String engineVersion;
    private String nodeId;
    private boolean enabled;

    public AuditService(SnapshotStore snapshotStore, RuleRepository ruleRepository,
                        ListRepository listRepository, StrategyRepository strategyRepository) {
        this.snapshotStore = snapshotStore;
        this.ruleRepository = ruleRepository;
        this.listRepository = listRepository;
        this.strategyRepository = strategyRepository;
        this.engineVersion = "1.0.0";
        this.nodeId = UUID.randomUUID().toString().substring(0, 8);
        this.enabled = true;
    }

    public RiskSnapshot createSnapshot(RiskContext context, RiskResult result, RiskStrategy strategy) {
        if (!enabled) {
            return null;
        }

        RiskSnapshot snapshot = new RiskSnapshot();
        snapshot.setSnapshotId(generateSnapshotId());
        snapshot.setRequestId(context.getRequestId());
        snapshot.setConversationId(context.getConversationId());
        snapshot.setContext(context);
        snapshot.setResult(result);
        snapshot.setAppliedStrategy(strategy);
        snapshot.setEngineVersion(engineVersion);
        snapshot.setNodeId(nodeId);
        snapshot.setExecutionTime(result != null ? result.getExecutionTime() : 0);

        Map<String, Object> ruleVersions = new HashMap<String, Object>();
        ruleVersions.put("version", ruleRepository.getVersion());
        ruleVersions.put("count", ruleRepository.getRuleCount());
        snapshot.setRuleVersions(ruleVersions);

        Map<String, Object> listVersions = new HashMap<String, Object>();
        listVersions.put("version", listRepository.getVersion());
        listVersions.put("blacklistSize", listRepository.getBlacklistSize());
        listVersions.put("whitelistSize", listRepository.getWhitelistSize());
        snapshot.setListVersions(listVersions);

        snapshot.setStrategyVersion(strategyRepository.getVersion());

        snapshotStore.save(snapshot);

        return snapshot;
    }

    public RiskSnapshot getSnapshot(String snapshotId) {
        return snapshotStore.get(snapshotId);
    }

    public long getSnapshotCount() {
        return snapshotStore.count();
    }

    private String generateSnapshotId() {
        return "snap_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public SnapshotStore getSnapshotStore() {
        return snapshotStore;
    }

    public String getEngineVersion() {
        return engineVersion;
    }

    public void setEngineVersion(String engineVersion) {
        this.engineVersion = engineVersion;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
