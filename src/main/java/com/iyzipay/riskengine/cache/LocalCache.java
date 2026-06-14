package com.iyzipay.riskengine.cache;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class LocalCache implements RiskCache {
    private final ConcurrentHashMap<String, CacheEntry> cache;
    private final int maxSize;
    private final long defaultTtlMillis;
    private final AtomicLong hitCount;
    private final AtomicLong missCount;
    private final AtomicLong evictionCount;
    private final ScheduledExecutorService cleanupScheduler;

    public LocalCache() {
        this(10000, 5, TimeUnit.MINUTES);
    }

    public LocalCache(int maxSize, long defaultTtl, TimeUnit defaultTtlUnit) {
        this.maxSize = maxSize;
        this.defaultTtlMillis = defaultTtlUnit.toMillis(defaultTtl);
        this.cache = new ConcurrentHashMap<String, CacheEntry>(maxSize);
        this.hitCount = new AtomicLong(0);
        this.missCount = new AtomicLong(0);
        this.evictionCount = new AtomicLong(0);
        this.cleanupScheduler = Executors.newSingleThreadScheduledExecutor();
        startCleanupTask();
    }

    private void startCleanupTask() {
        cleanupScheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                cleanupExpiredEntries();
            }
        }, 60, 60, TimeUnit.SECONDS);
    }

    @Override
    public void put(String key, Object value) {
        put(key, value, defaultTtlMillis, TimeUnit.MILLISECONDS);
    }

    @Override
    public void put(String key, Object value, long ttl, TimeUnit ttlUnit) {
        if (key == null || value == null) {
            return;
        }

        long expireTime = ttl > 0 ? System.currentTimeMillis() + ttlUnit.toMillis(ttl) : Long.MAX_VALUE;
        CacheEntry entry = new CacheEntry(value, expireTime);

        if (cache.size() >= maxSize && !cache.containsKey(key)) {
            evictOldestEntries();
        }

        cache.put(key, entry);
    }

    @Override
    public Object get(String key) {
        if (key == null) {
            return null;
        }

        CacheEntry entry = cache.get(key);
        if (entry == null) {
            missCount.incrementAndGet();
            return null;
        }

        if (entry.isExpired()) {
            cache.remove(key);
            evictionCount.incrementAndGet();
            missCount.incrementAndGet();
            return null;
        }

        entry.updateAccessTime();
        hitCount.incrementAndGet();
        return entry.getValue();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object value = get(key);
        if (value == null) {
            return null;
        }
        if (type.isInstance(value)) {
            return (T) value;
        }
        return null;
    }

    @Override
    public boolean remove(String key) {
        if (key == null) {
            return false;
        }
        return cache.remove(key) != null;
    }

    @Override
    public boolean containsKey(String key) {
        if (key == null) {
            return false;
        }
        CacheEntry entry = cache.get(key);
        if (entry == null) {
            return false;
        }
        if (entry.isExpired()) {
            cache.remove(key);
            return false;
        }
        return true;
    }

    @Override
    public void clear() {
        cache.clear();
    }

    @Override
    public long size() {
        return cache.size();
    }

    @Override
    public CacheStats getStats() {
        return new CacheStats(hitCount.get(), missCount.get(), evictionCount.get(), cache.size());
    }

    private void evictOldestEntries() {
        int toEvict = Math.max(1, maxSize / 10);
        LinkedHashMap<String, CacheEntry> sortedMap = new LinkedHashMap<String, CacheEntry>(cache);
        Iterator<Map.Entry<String, CacheEntry>> iterator = sortedMap.entrySet().iterator();

        int evicted = 0;
        while (iterator.hasNext() && evicted < toEvict) {
            Map.Entry<String, CacheEntry> entry = iterator.next();
            cache.remove(entry.getKey());
            evicted++;
        }
        evictionCount.addAndGet(evicted);
    }

    private void cleanupExpiredEntries() {
        Iterator<Map.Entry<String, CacheEntry>> iterator = cache.entrySet().iterator();
        int removed = 0;
        while (iterator.hasNext()) {
            Map.Entry<String, CacheEntry> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                iterator.remove();
                removed++;
            }
        }
        if (removed > 0) {
            evictionCount.addAndGet(removed);
        }
    }

    public void shutdown() {
        cleanupScheduler.shutdown();
    }

    private static class CacheEntry {
        private final Object value;
        private final long expireTime;
        private long lastAccessTime;

        public CacheEntry(Object value, long expireTime) {
            this.value = value;
            this.expireTime = expireTime;
            this.lastAccessTime = System.currentTimeMillis();
        }

        public Object getValue() {
            return value;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }

        public long getLastAccessTime() {
            return lastAccessTime;
        }

        public void updateAccessTime() {
            this.lastAccessTime = System.currentTimeMillis();
        }
    }
}
