package com.iyzipay.riskengine.cache;

import java.util.concurrent.TimeUnit;

public interface RiskCache {
    void put(String key, Object value);

    void put(String key, Object value, long ttl, TimeUnit ttlUnit);

    Object get(String key);

    <T> T get(String key, Class<T> type);

    boolean remove(String key);

    boolean containsKey(String key);

    void clear();

    long size();

    CacheStats getStats();

    class CacheStats {
        private long hitCount;
        private long missCount;
        private long evictionCount;
        private long size;

        public CacheStats() {
        }

        public CacheStats(long hitCount, long missCount, long evictionCount, long size) {
            this.hitCount = hitCount;
            this.missCount = missCount;
            this.evictionCount = evictionCount;
            this.size = size;
        }

        public long getHitCount() {
            return hitCount;
        }

        public void setHitCount(long hitCount) {
            this.hitCount = hitCount;
        }

        public long getMissCount() {
            return missCount;
        }

        public void setMissCount(long missCount) {
            this.missCount = missCount;
        }

        public long getEvictionCount() {
            return evictionCount;
        }

        public void setEvictionCount(long evictionCount) {
            this.evictionCount = evictionCount;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }

        public double getHitRate() {
            long total = hitCount + missCount;
            if (total == 0) {
                return 0.0;
            }
            return (double) hitCount / total;
        }
    }
}
