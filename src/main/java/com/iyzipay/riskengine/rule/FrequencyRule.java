package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.cache.RiskCache;
import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class FrequencyRule extends AbstractRiskRule {
    private static final long serialVersionUID = 1L;

    private int maxCount;
    private long timeWindowMillis;
    private String dimension;
    private transient RiskCache cache;

    public FrequencyRule() {
        super();
        this.ruleType = "FREQUENCY";
    }

    public FrequencyRule(String id, String name, int score, int maxCount, long timeWindow, TimeUnit timeUnit, String dimension) {
        super(id, name, score);
        this.ruleType = "FREQUENCY";
        this.maxCount = maxCount;
        this.timeWindowMillis = timeUnit.toMillis(timeWindow);
        this.dimension = dimension;
    }

    @Override
    public HitDetail evaluate(RiskContext context) {
        if (!enabled || cache == null) {
            return null;
        }

        String key = buildCacheKey(context);
        if (key == null) {
            return null;
        }

        FrequencyCounter counter = (FrequencyCounter) cache.get(key, FrequencyCounter.class);
        long currentTime = System.currentTimeMillis();

        if (counter == null) {
            counter = new FrequencyCounter();
            counter.setWindowStart(currentTime);
            counter.setCount(1);
            cache.put(key, counter, timeWindowMillis, TimeUnit.MILLISECONDS);
            return null;
        }

        if (currentTime - counter.getWindowStart() > timeWindowMillis) {
            counter.setWindowStart(currentTime);
            counter.setCount(1);
            cache.put(key, counter, timeWindowMillis, TimeUnit.MILLISECONDS);
            return null;
        }

        int newCount = counter.getCount() + 1;
        counter.setCount(newCount);
        cache.put(key, counter, timeWindowMillis, TimeUnit.MILLISECONDS);

        if (newCount > maxCount) {
            HitDetail hit = createHitDetail(context,
                    dimension + "频率过高: " + newCount + "次/" + (timeWindowMillis / 1000) + "秒");
            hit.addHitData("dimension", dimension);
            hit.addHitData("count", newCount);
            hit.addHitData("maxCount", maxCount);
            hit.addHitData("timeWindowSeconds", timeWindowMillis / 1000);
            return hit;
        }

        return null;
    }

    private String buildCacheKey(RiskContext context) {
        String prefix = "freq:" + id + ":";
        if ("IP".equals(dimension)) {
            return context.getBuyerIp() != null ? prefix + context.getBuyerIp() : null;
        } else if ("USER".equals(dimension)) {
            return context.getBuyerId() != null ? prefix + context.getBuyerId() : null;
        } else if ("CARD".equals(dimension)) {
            return context.getCardToken() != null ? prefix + context.getCardToken() : null;
        } else if ("DEVICE".equals(dimension)) {
            return context.getDeviceFingerprint() != null && context.getDeviceFingerprint().getDeviceId() != null
                    ? prefix + context.getDeviceFingerprint().getDeviceId() : null;
        } else if ("EMAIL".equals(dimension)) {
            return context.getBuyerEmail() != null ? prefix + context.getBuyerEmail() : null;
        }
        return null;
    }

    public void setCache(RiskCache cache) {
        this.cache = cache;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    public long getTimeWindowMillis() {
        return timeWindowMillis;
    }

    public void setTimeWindowMillis(long timeWindowMillis) {
        this.timeWindowMillis = timeWindowMillis;
    }

    public String getDimension() {
        return dimension;
    }

    public void setDimension(String dimension) {
        this.dimension = dimension;
    }

    private static class FrequencyCounter implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private long windowStart;
        private int count;

        public long getWindowStart() {
            return windowStart;
        }

        public void setWindowStart(long windowStart) {
            this.windowStart = windowStart;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }
}
