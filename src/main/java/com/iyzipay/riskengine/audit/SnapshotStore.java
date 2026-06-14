package com.iyzipay.riskengine.audit;

import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;

import java.util.List;

public interface SnapshotStore {
    void save(RiskSnapshot snapshot);

    RiskSnapshot get(String snapshotId);

    List<RiskSnapshot> getByRequestId(String requestId);

    List<RiskSnapshot> getByConversationId(String conversationId);

    List<RiskSnapshot> getByTimeRange(long startTime, long endTime);

    List<RiskSnapshot> getByDecision(String decision, long startTime, long endTime);

    long count();
}
