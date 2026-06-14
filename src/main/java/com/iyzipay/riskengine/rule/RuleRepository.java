package com.iyzipay.riskengine.rule;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import com.iyzipay.riskengine.cache.RiskCache;

public class RuleRepository {
    private final Map<String, RiskRule> ruleMap;
    private final Map<String, List<RiskRule>> rulesByType;
    private final RiskCache cache;
    private final ScheduledExecutorService scheduler;
    private final AtomicLong version;
    private volatile boolean hotReloadEnabled;
    private long reloadIntervalSeconds;

    public RuleRepository() {
        this.ruleMap = new ConcurrentHashMap<String, RiskRule>();
        this.rulesByType = new ConcurrentHashMap<String, List<RiskRule>>();
        this.cache = null;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.version = new AtomicLong(0);
        this.hotReloadEnabled = false;
        this.reloadIntervalSeconds = 60;
    }

    public RuleRepository(RiskCache cache) {
        this.ruleMap = new ConcurrentHashMap<String, RiskRule>();
        this.rulesByType = new ConcurrentHashMap<String, List<RiskRule>>();
        this.cache = cache;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.version = new AtomicLong(0);
        this.hotReloadEnabled = false;
        this.reloadIntervalSeconds = 60;
    }

    public void addRule(RiskRule rule) {
        if (rule == null || rule.getId() == null) {
            return;
        }
        ruleMap.put(rule.getId(), rule);
        addRuleByType(rule);
        if (rule instanceof FrequencyRule) {
            ((FrequencyRule) rule).setCache(cache);
        }
        version.incrementAndGet();
    }

    public void removeRule(String ruleId) {
        RiskRule rule = ruleMap.remove(ruleId);
        if (rule != null) {
            removeRuleByType(rule);
            version.incrementAndGet();
        }
    }

    public RiskRule getRule(String ruleId) {
        return ruleMap.get(ruleId);
    }

    public List<RiskRule> getAllRules() {
        return new ArrayList<RiskRule>(ruleMap.values());
    }

    public List<RiskRule> getRulesByType(String ruleType) {
        List<RiskRule> rules = rulesByType.get(ruleType);
        return rules != null ? new ArrayList<RiskRule>(rules) : new ArrayList<RiskRule>();
    }

    public List<RiskRule> getEnabledRules() {
        List<RiskRule> enabledRules = new ArrayList<RiskRule>();
        for (RiskRule rule : ruleMap.values()) {
            if (rule.isEnabled()) {
                enabledRules.add(rule);
            }
        }
        return enabledRules;
    }

    public void loadRules(List<RiskRule> rules) {
        ruleMap.clear();
        rulesByType.clear();
        if (rules != null) {
            for (RiskRule rule : rules) {
                if (rule != null && rule.getId() != null) {
                    ruleMap.put(rule.getId(), rule);
                    addRuleByType(rule);
                    if (rule instanceof FrequencyRule) {
                        ((FrequencyRule) rule).setCache(cache);
                    }
                }
            }
        }
        version.incrementAndGet();
    }

    public void startHotReload(long intervalSeconds, final RuleDataLoader loader) {
        this.hotReloadEnabled = true;
        this.reloadIntervalSeconds = intervalSeconds;
        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    List<RiskRule> rules = loader.load();
                    if (rules != null) {
                        loadRules(rules);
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

    public int getRuleCount() {
        return ruleMap.size();
    }

    private void addRuleByType(RiskRule rule) {
        String type = rule.getRuleType();
        if (type == null) {
            return;
        }
        List<RiskRule> rules = rulesByType.get(type);
        if (rules == null) {
            rules = new ArrayList<RiskRule>();
            rulesByType.put(type, rules);
        }
        rules.add(rule);
    }

    private void removeRuleByType(RiskRule rule) {
        String type = rule.getRuleType();
        if (type == null) {
            return;
        }
        List<RiskRule> rules = rulesByType.get(type);
        if (rules != null) {
            rules.remove(rule);
        }
    }

    public interface RuleDataLoader {
        List<RiskRule> load();
    }
}
