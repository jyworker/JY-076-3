package com.iyzipay.riskengine;

import com.iyzipay.riskengine.audit.AuditService;
import com.iyzipay.riskengine.audit.InMemorySnapshotStore;
import com.iyzipay.riskengine.audit.ReplayService;
import com.iyzipay.riskengine.audit.SnapshotStore;
import com.iyzipay.riskengine.cache.LocalCache;
import com.iyzipay.riskengine.cache.RiskCache;
import com.iyzipay.riskengine.list.ListManager;
import com.iyzipay.riskengine.list.ListRepository;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.rule.RuleEngine;
import com.iyzipay.riskengine.rule.RuleRepository;
import com.iyzipay.riskengine.score.DeviceFingerprintScorer;
import com.iyzipay.riskengine.strategy.StrategyEngine;
import com.iyzipay.riskengine.strategy.StrategyRepository;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

public class RiskEngine {
    private final RiskCache cache;
    private final ListRepository listRepository;
    private final ListManager listManager;
    private final RuleRepository ruleRepository;
    private final RuleEngine ruleEngine;
    private final StrategyRepository strategyRepository;
    private final StrategyEngine strategyEngine;
    private final DeviceFingerprintScorer deviceScorer;
    private final SnapshotStore snapshotStore;
    private final AuditService auditService;
    private final ReplayService replayService;
    private final ExecutorService asyncExecutor;
    private final AtomicLong requestCount;
    private final AtomicLong rejectCount;
    private final AtomicLong reviewCount;
    private final AtomicLong totalLatency;
    private boolean auditEnabled;
    private boolean asyncAudit;

    private RiskEngine(Builder builder) {
        this.cache = builder.cache != null ? builder.cache : new LocalCache();
        this.listRepository = builder.listRepository != null ? builder.listRepository : new ListRepository(cache);
        this.listManager = builder.listManager != null ? builder.listManager : new ListManager(listRepository);
        this.ruleRepository = builder.ruleRepository != null ? builder.ruleRepository : new RuleRepository(cache);
        this.ruleEngine = builder.ruleEngine != null ? builder.ruleEngine : new RuleEngine(ruleRepository);
        this.strategyRepository = builder.strategyRepository != null ? builder.strategyRepository : new StrategyRepository();
        this.deviceScorer = builder.deviceScorer != null ? builder.deviceScorer : new DeviceFingerprintScorer();
        this.strategyEngine = new StrategyEngine(strategyRepository, ruleEngine, listManager, deviceScorer);
        this.snapshotStore = builder.snapshotStore != null ? builder.snapshotStore : new InMemorySnapshotStore();
        this.auditService = new AuditService(snapshotStore, ruleRepository, listRepository, strategyRepository);
        this.replayService = new ReplayService(snapshotStore, strategyEngine);
        this.asyncExecutor = Executors.newFixedThreadPool(builder.asyncAuditThreads);
        this.requestCount = new AtomicLong(0);
        this.rejectCount = new AtomicLong(0);
        this.reviewCount = new AtomicLong(0);
        this.totalLatency = new AtomicLong(0);
        this.auditEnabled = builder.auditEnabled;
        this.asyncAudit = builder.asyncAudit;
    }

    public RiskResult evaluate(RiskContext context) {
        if (context == null) {
            throw new IllegalArgumentException("RiskContext cannot be null");
        }

        if (context.getRequestId() == null) {
            context.setRequestId(generateRequestId());
        }

        long startTime = System.currentTimeMillis();
        requestCount.incrementAndGet();

        RiskResult result = strategyEngine.execute(context);

        long latency = System.currentTimeMillis() - startTime;
        result.setExecutionTime(latency);
        totalLatency.addAndGet(latency);

        if (result.getDecision() == com.iyzipay.riskengine.model.RiskDecision.REJECT) {
            rejectCount.incrementAndGet();
        } else if (result.getDecision() == com.iyzipay.riskengine.model.RiskDecision.REVIEW) {
            reviewCount.incrementAndGet();
        }

        if (auditEnabled && auditService.isEnabled()) {
            final com.iyzipay.riskengine.strategy.RiskStrategy strategy = strategyRepository.getStrategy(result.getAppliedStrategyId());
            if (asyncAudit) {
                final RiskContext finalContext = context;
                final RiskResult finalResult = result;
                asyncExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        auditService.createSnapshot(finalContext, finalResult, strategy);
                    }
                });
            } else {
                auditService.createSnapshot(context, result, strategy);
            }
        }

        return result;
    }

    public RiskResult evaluateWithStrategy(RiskContext context, String strategyId) {
        if (context == null) {
            throw new IllegalArgumentException("RiskContext cannot be null");
        }

        if (context.getRequestId() == null) {
            context.setRequestId(generateRequestId());
        }

        long startTime = System.currentTimeMillis();
        requestCount.incrementAndGet();

        RiskResult result = strategyEngine.executeStrategy(context, strategyId);

        long latency = System.currentTimeMillis() - startTime;
        result.setExecutionTime(latency);
        totalLatency.addAndGet(latency);

        if (result.getDecision() == com.iyzipay.riskengine.model.RiskDecision.REJECT) {
            rejectCount.incrementAndGet();
        } else if (result.getDecision() == com.iyzipay.riskengine.model.RiskDecision.REVIEW) {
            reviewCount.incrementAndGet();
        }

        if (auditEnabled && auditService.isEnabled()) {
            final com.iyzipay.riskengine.strategy.RiskStrategy strategy = strategyRepository.getStrategy(strategyId);
            if (asyncAudit) {
                final RiskContext finalContext = context;
                final RiskResult finalResult = result;
                asyncExecutor.submit(new Runnable() {
                    @Override
                    public void run() {
                        auditService.createSnapshot(finalContext, finalResult, strategy);
                    }
                });
            } else {
                auditService.createSnapshot(context, result, strategy);
            }
        }

        return result;
    }

    private String generateRequestId() {
        return "req_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    public RiskCache getCache() {
        return cache;
    }

    public ListRepository getListRepository() {
        return listRepository;
    }

    public ListManager getListManager() {
        return listManager;
    }

    public RuleRepository getRuleRepository() {
        return ruleRepository;
    }

    public RuleEngine getRuleEngine() {
        return ruleEngine;
    }

    public StrategyRepository getStrategyRepository() {
        return strategyRepository;
    }

    public StrategyEngine getStrategyEngine() {
        return strategyEngine;
    }

    public DeviceFingerprintScorer getDeviceScorer() {
        return deviceScorer;
    }

    public AuditService getAuditService() {
        return auditService;
    }

    public ReplayService getReplayService() {
        return replayService;
    }

    public SnapshotStore getSnapshotStore() {
        return snapshotStore;
    }

    public boolean isAuditEnabled() {
        return auditEnabled;
    }

    public void setAuditEnabled(boolean auditEnabled) {
        this.auditEnabled = auditEnabled;
    }

    public boolean isAsyncAudit() {
        return asyncAudit;
    }

    public void setAsyncAudit(boolean asyncAudit) {
        this.asyncAudit = asyncAudit;
    }

    public EngineStats getStats() {
        long requests = requestCount.get();
        EngineStats stats = new EngineStats();
        stats.setTotalRequests(requests);
        stats.setRejectCount(rejectCount.get());
        stats.setReviewCount(reviewCount.get());
        stats.setApproveCount(requests - rejectCount.get() - reviewCount.get());
        stats.setAvgLatencyMs(requests > 0 ? (double) totalLatency.get() / requests : 0);
        stats.setRejectRate(requests > 0 ? (double) rejectCount.get() / requests : 0);
        stats.setRuleCount(ruleRepository.getRuleCount());
        stats.setStrategyCount(strategyRepository.getStrategyCount());
        stats.setBlacklistSize(listRepository.getBlacklistSize());
        stats.setWhitelistSize(listRepository.getWhitelistSize());
        stats.setSnapshotCount(snapshotStore.count());
        stats.setCacheHitRate(cache.getStats().getHitRate());
        return stats;
    }

    public void shutdown() {
        asyncExecutor.shutdown();
        if (cache instanceof LocalCache) {
            ((LocalCache) cache).shutdown();
        }
        listRepository.stopHotReload();
        ruleRepository.stopHotReload();
        strategyRepository.stopHotReload();
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private RiskCache cache;
        private ListRepository listRepository;
        private ListManager listManager;
        private RuleRepository ruleRepository;
        private RuleEngine ruleEngine;
        private StrategyRepository strategyRepository;
        private DeviceFingerprintScorer deviceScorer;
        private SnapshotStore snapshotStore;
        private boolean auditEnabled = true;
        private boolean asyncAudit = true;
        private int asyncAuditThreads = 4;

        private Builder() {
        }

        public Builder cache(RiskCache cache) {
            this.cache = cache;
            return this;
        }

        public Builder listRepository(ListRepository listRepository) {
            this.listRepository = listRepository;
            return this;
        }

        public Builder listManager(ListManager listManager) {
            this.listManager = listManager;
            return this;
        }

        public Builder ruleRepository(RuleRepository ruleRepository) {
            this.ruleRepository = ruleRepository;
            return this;
        }

        public Builder ruleEngine(RuleEngine ruleEngine) {
            this.ruleEngine = ruleEngine;
            return this;
        }

        public Builder strategyRepository(StrategyRepository strategyRepository) {
            this.strategyRepository = strategyRepository;
            return this;
        }

        public Builder deviceScorer(DeviceFingerprintScorer deviceScorer) {
            this.deviceScorer = deviceScorer;
            return this;
        }

        public Builder snapshotStore(SnapshotStore snapshotStore) {
            this.snapshotStore = snapshotStore;
            return this;
        }

        public Builder auditEnabled(boolean auditEnabled) {
            this.auditEnabled = auditEnabled;
            return this;
        }

        public Builder asyncAudit(boolean asyncAudit) {
            this.asyncAudit = asyncAudit;
            return this;
        }

        public Builder asyncAuditThreads(int asyncAuditThreads) {
            this.asyncAuditThreads = asyncAuditThreads;
            return this;
        }

        public RiskEngine build() {
            return new RiskEngine(this);
        }
    }

    public static class EngineStats {
        private long totalRequests;
        private long approveCount;
        private long rejectCount;
        private long reviewCount;
        private double avgLatencyMs;
        private double rejectRate;
        private int ruleCount;
        private int strategyCount;
        private int blacklistSize;
        private int whitelistSize;
        private long snapshotCount;
        private double cacheHitRate;

        public long getTotalRequests() {
            return totalRequests;
        }

        public void setTotalRequests(long totalRequests) {
            this.totalRequests = totalRequests;
        }

        public long getApproveCount() {
            return approveCount;
        }

        public void setApproveCount(long approveCount) {
            this.approveCount = approveCount;
        }

        public long getRejectCount() {
            return rejectCount;
        }

        public void setRejectCount(long rejectCount) {
            this.rejectCount = rejectCount;
        }

        public long getReviewCount() {
            return reviewCount;
        }

        public void setReviewCount(long reviewCount) {
            this.reviewCount = reviewCount;
        }

        public double getAvgLatencyMs() {
            return avgLatencyMs;
        }

        public void setAvgLatencyMs(double avgLatencyMs) {
            this.avgLatencyMs = avgLatencyMs;
        }

        public double getRejectRate() {
            return rejectRate;
        }

        public void setRejectRate(double rejectRate) {
            this.rejectRate = rejectRate;
        }

        public int getRuleCount() {
            return ruleCount;
        }

        public void setRuleCount(int ruleCount) {
            this.ruleCount = ruleCount;
        }

        public int getStrategyCount() {
            return strategyCount;
        }

        public void setStrategyCount(int strategyCount) {
            this.strategyCount = strategyCount;
        }

        public int getBlacklistSize() {
            return blacklistSize;
        }

        public void setBlacklistSize(int blacklistSize) {
            this.blacklistSize = blacklistSize;
        }

        public int getWhitelistSize() {
            return whitelistSize;
        }

        public void setWhitelistSize(int whitelistSize) {
            this.whitelistSize = whitelistSize;
        }

        public long getSnapshotCount() {
            return snapshotCount;
        }

        public void setSnapshotCount(long snapshotCount) {
            this.snapshotCount = snapshotCount;
        }

        public double getCacheHitRate() {
            return cacheHitRate;
        }

        public void setCacheHitRate(double cacheHitRate) {
            this.cacheHitRate = cacheHitRate;
        }
    }
}
