package com.iyzipay.riskengine.audit;

import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.strategy.StrategyEngine;

import java.util.ArrayList;
import java.util.List;

public class ReplayService {
    private final SnapshotStore snapshotStore;
    private final StrategyEngine strategyEngine;

    public ReplayService(SnapshotStore snapshotStore, StrategyEngine strategyEngine) {
        this.snapshotStore = snapshotStore;
        this.strategyEngine = strategyEngine;
    }

    public ReplayResult replayBySnapshotId(String snapshotId) {
        RiskSnapshot snapshot = snapshotStore.get(snapshotId);
        if (snapshot == null) {
            return null;
        }
        return replay(snapshot);
    }

    public ReplayResult replay(RiskSnapshot snapshot) {
        if (snapshot == null || snapshot.getContext() == null) {
            return null;
        }

        RiskContext context = snapshot.getContext();
        RiskResult originalResult = snapshot.getResult();

        RiskResult newResult = strategyEngine.execute(context);

        ReplayResult replayResult = new ReplayResult();
        replayResult.setOriginalSnapshot(snapshot);
        replayResult.setOriginalResult(originalResult);
        replayResult.setNewResult(newResult);
        replayResult.setDecisionChanged(originalResult != null
                && newResult.getDecision() != originalResult.getDecision());
        replayResult.setScoreDiff(newResult.getTotalScore() - (originalResult != null ? originalResult.getTotalScore() : 0));
        replayResult.setHitCountDiff(newResult.getHitDetails().size()
                - (originalResult != null ? originalResult.getHitDetails().size() : 0));

        return replayResult;
    }

    public List<ReplayResult> replayByTimeRange(long startTime, long endTime) {
        List<RiskSnapshot> snapshots = snapshotStore.getByTimeRange(startTime, endTime);
        List<ReplayResult> results = new ArrayList<ReplayResult>();
        for (RiskSnapshot snapshot : snapshots) {
            ReplayResult replayResult = replay(snapshot);
            if (replayResult != null) {
                results.add(replayResult);
            }
        }
        return results;
    }

    public ReplaySummary replaySummaryByTimeRange(long startTime, long endTime) {
        List<RiskSnapshot> snapshots = snapshotStore.getByTimeRange(startTime, endTime);
        ReplaySummary summary = new ReplaySummary();
        summary.setTotalCount(snapshots.size());

        int decisionChangeCount = 0;
        int approveToReject = 0;
        int rejectToApprove = 0;
        int totalScoreDiff = 0;

        for (RiskSnapshot snapshot : snapshots) {
            ReplayResult replayResult = replay(snapshot);
            if (replayResult != null && replayResult.isDecisionChanged()) {
                decisionChangeCount++;
                if (replayResult.getOriginalResult() != null) {
                    String originalDecision = replayResult.getOriginalResult().getDecision().name();
                    String newDecision = replayResult.getNewResult().getDecision().name();
                    if ("APPROVE".equals(originalDecision) && "REJECT".equals(newDecision)) {
                        approveToReject++;
                    }
                    if ("REJECT".equals(originalDecision) && "APPROVE".equals(newDecision)) {
                        rejectToApprove++;
                    }
                }
            }
            if (replayResult != null) {
                totalScoreDiff += replayResult.getScoreDiff();
            }
        }

        summary.setDecisionChangeCount(decisionChangeCount);
        summary.setApproveToRejectCount(approveToReject);
        summary.setRejectToApproveCount(rejectToApprove);
        summary.setAvgScoreDiff(snapshots.size() > 0 ? (double) totalScoreDiff / snapshots.size() : 0);

        return summary;
    }

    public static class ReplayResult {
        private RiskSnapshot originalSnapshot;
        private RiskResult originalResult;
        private RiskResult newResult;
        private boolean decisionChanged;
        private int scoreDiff;
        private int hitCountDiff;

        public RiskSnapshot getOriginalSnapshot() {
            return originalSnapshot;
        }

        public void setOriginalSnapshot(RiskSnapshot originalSnapshot) {
            this.originalSnapshot = originalSnapshot;
        }

        public RiskResult getOriginalResult() {
            return originalResult;
        }

        public void setOriginalResult(RiskResult originalResult) {
            this.originalResult = originalResult;
        }

        public RiskResult getNewResult() {
            return newResult;
        }

        public void setNewResult(RiskResult newResult) {
            this.newResult = newResult;
        }

        public boolean isDecisionChanged() {
            return decisionChanged;
        }

        public void setDecisionChanged(boolean decisionChanged) {
            this.decisionChanged = decisionChanged;
        }

        public int getScoreDiff() {
            return scoreDiff;
        }

        public void setScoreDiff(int scoreDiff) {
            this.scoreDiff = scoreDiff;
        }

        public int getHitCountDiff() {
            return hitCountDiff;
        }

        public void setHitCountDiff(int hitCountDiff) {
            this.hitCountDiff = hitCountDiff;
        }
    }

    public static class ReplaySummary {
        private int totalCount;
        private int decisionChangeCount;
        private int approveToRejectCount;
        private int rejectToApproveCount;
        private double avgScoreDiff;

        public int getTotalCount() {
            return totalCount;
        }

        public void setTotalCount(int totalCount) {
            this.totalCount = totalCount;
        }

        public int getDecisionChangeCount() {
            return decisionChangeCount;
        }

        public void setDecisionChangeCount(int decisionChangeCount) {
            this.decisionChangeCount = decisionChangeCount;
        }

        public int getApproveToRejectCount() {
            return approveToRejectCount;
        }

        public void setApproveToRejectCount(int approveToRejectCount) {
            this.approveToRejectCount = approveToRejectCount;
        }

        public int getRejectToApproveCount() {
            return rejectToApproveCount;
        }

        public void setRejectToApproveCount(int rejectToApproveCount) {
            this.rejectToApproveCount = rejectToApproveCount;
        }

        public double getAvgScoreDiff() {
            return avgScoreDiff;
        }

        public void setAvgScoreDiff(double avgScoreDiff) {
            this.avgScoreDiff = avgScoreDiff;
        }
    }
}
