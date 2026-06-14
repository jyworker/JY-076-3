package com.iyzipay.riskengine.strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class StrategyRepository {
    private final Map<String, RiskStrategy> strategyMap;
    private final Map<String, List<RiskStrategy>> strategiesByScene;
    private final ScheduledExecutorService scheduler;
    private final AtomicLong version;
    private volatile boolean hotReloadEnabled;
    private long reloadIntervalSeconds;
    private RiskStrategy defaultStrategy;

    public StrategyRepository() {
        this.strategyMap = new ConcurrentHashMap<String, RiskStrategy>();
        this.strategiesByScene = new ConcurrentHashMap<String, List<RiskStrategy>>();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.version = new AtomicLong(0);
        this.hotReloadEnabled = false;
        this.reloadIntervalSeconds = 60;
        this.defaultStrategy = createDefaultStrategy();
    }

    private RiskStrategy createDefaultStrategy() {
        RiskStrategy strategy = new RiskStrategy();
        strategy.setId("default_strategy");
        strategy.setName("默认风控策略");
        strategy.setDescription("系统默认风控策略");
        strategy.setEnabled(true);
        strategy.setPriority(0);
        strategy.setScene("default");
        strategy.setListCheckEnabled(true);
        strategy.setDeviceScoreEnabled(true);
        strategy.setApproveThreshold(30);
        strategy.setReviewThreshold(60);
        strategy.setRejectThreshold(80);
        return strategy;
    }

    public void addStrategy(RiskStrategy strategy) {
        if (strategy == null || strategy.getId() == null) {
            return;
        }
        strategyMap.put(strategy.getId(), strategy);
        addStrategyByScene(strategy);
        version.incrementAndGet();
    }

    public void removeStrategy(String strategyId) {
        RiskStrategy strategy = strategyMap.remove(strategyId);
        if (strategy != null) {
            removeStrategyByScene(strategy);
            version.incrementAndGet();
        }
    }

    public RiskStrategy getStrategy(String strategyId) {
        return strategyMap.get(strategyId);
    }

    public List<RiskStrategy> getAllStrategies() {
        return new ArrayList<RiskStrategy>(strategyMap.values());
    }

    public List<RiskStrategy> getStrategiesByScene(String scene) {
        List<RiskStrategy> strategies = strategiesByScene.get(scene);
        if (strategies != null) {
            List<RiskStrategy> result = new ArrayList<RiskStrategy>(strategies);
            Collections.sort(result, new Comparator<RiskStrategy>() {
                @Override
                public int compare(RiskStrategy s1, RiskStrategy s2) {
                    return Integer.compare(s2.getPriority(), s1.getPriority());
                }
            });
            return result;
        }
        return new ArrayList<RiskStrategy>();
    }

    public RiskStrategy getDefaultStrategy() {
        return defaultStrategy;
    }

    public void setDefaultStrategy(RiskStrategy defaultStrategy) {
        this.defaultStrategy = defaultStrategy;
    }

    public RiskStrategy getStrategyForScene(String scene) {
        List<RiskStrategy> strategies = getStrategiesByScene(scene);
        if (!strategies.isEmpty()) {
            for (RiskStrategy strategy : strategies) {
                if (strategy.isEnabled()) {
                    return strategy;
                }
            }
        }
        return defaultStrategy;
    }

    public void loadStrategies(List<RiskStrategy> strategies) {
        strategyMap.clear();
        strategiesByScene.clear();
        if (strategies != null) {
            for (RiskStrategy strategy : strategies) {
                if (strategy != null && strategy.getId() != null) {
                    strategyMap.put(strategy.getId(), strategy);
                    addStrategyByScene(strategy);
                }
            }
        }
        version.incrementAndGet();
    }

    public void startHotReload(long intervalSeconds, final StrategyDataLoader loader) {
        this.hotReloadEnabled = true;
        this.reloadIntervalSeconds = intervalSeconds;
        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    List<RiskStrategy> strategies = loader.load();
                    if (strategies != null) {
                        loadStrategies(strategies);
                    }
                } catch (Exception e) {
                }
            }
        }, 0, intervalSeconds, TimeUnit.SECONDS);
    }

    public void stopHotReload() {
        this.hotReloadEnabled = false;
        scheduler.shutdown();
    }

    public long getVersion() {
        return version.get();
    }

    public boolean isHotReloadEnabled() {
        return hotReloadEnabled;
    }

    public int getStrategyCount() {
        return strategyMap.size();
    }

    private void addStrategyByScene(RiskStrategy strategy) {
        String scene = strategy.getScene();
        if (scene == null) {
            return;
        }
        List<RiskStrategy> strategies = strategiesByScene.get(scene);
        if (strategies == null) {
            strategies = new ArrayList<RiskStrategy>();
            strategiesByScene.put(scene, strategies);
        }
        strategies.add(strategy);
    }

    private void removeStrategyByScene(RiskStrategy strategy) {
        String scene = strategy.getScene();
        if (scene == null) {
            return;
        }
        List<RiskStrategy> strategies = strategiesByScene.get(scene);
        if (strategies != null) {
            strategies.remove(strategy);
        }
    }

    public interface StrategyDataLoader {
        List<RiskStrategy> load();
    }
}
