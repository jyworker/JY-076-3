package com.iyzipay.riskengine.list;

import com.iyzipay.riskengine.cache.RiskCache;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class ListRepository {
    private final Map<String, ListEntry> blacklistMap;
    private final Map<String, ListEntry> whitelistMap;
    private final RiskCache cache;
    private final ScheduledExecutorService scheduler;
    private final AtomicLong version;
    private volatile boolean hotReloadEnabled;
    private long reloadIntervalSeconds;

    public ListRepository() {
        this.blacklistMap = new ConcurrentHashMap<String, ListEntry>();
        this.whitelistMap = new ConcurrentHashMap<String, ListEntry>();
        this.cache = null;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.version = new AtomicLong(0);
        this.hotReloadEnabled = false;
        this.reloadIntervalSeconds = 60;
    }

    public ListRepository(RiskCache cache) {
        this.blacklistMap = new ConcurrentHashMap<String, ListEntry>();
        this.whitelistMap = new ConcurrentHashMap<String, ListEntry>();
        this.cache = cache;
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.version = new AtomicLong(0);
        this.hotReloadEnabled = false;
        this.reloadIntervalSeconds = 60;
    }

    public void addEntry(ListEntry entry) {
        String key = buildKey(entry.getEntryType(), entry.getValue());
        if (entry.getListType() == ListType.BLACKLIST) {
            blacklistMap.put(key, entry);
        } else {
            whitelistMap.put(key, entry);
        }
        version.incrementAndGet();
    }

    public void removeEntry(ListType listType, String entryType, String value) {
        String key = buildKey(entryType, value);
        if (listType == ListType.BLACKLIST) {
            blacklistMap.remove(key);
        } else {
            whitelistMap.remove(key);
        }
        version.incrementAndGet();
    }

    public ListEntry getBlacklistEntry(String entryType, String value) {
        String key = buildKey(entryType, value);
        ListEntry entry = blacklistMap.get(key);
        if (entry != null && !entry.isValid()) {
            blacklistMap.remove(key);
            return null;
        }
        return entry;
    }

    public ListEntry getWhitelistEntry(String entryType, String value) {
        String key = buildKey(entryType, value);
        ListEntry entry = whitelistMap.get(key);
        if (entry != null && !entry.isValid()) {
            whitelistMap.remove(key);
            return null;
        }
        return entry;
    }

    public boolean isBlacklisted(String entryType, String value) {
        return getBlacklistEntry(entryType, value) != null;
    }

    public boolean isWhitelisted(String entryType, String value) {
        return getWhitelistEntry(entryType, value) != null;
    }

    public List<ListEntry> getAllBlacklistEntries() {
        return new ArrayList<ListEntry>(blacklistMap.values());
    }

    public List<ListEntry> getAllWhitelistEntries() {
        return new ArrayList<ListEntry>(whitelistMap.values());
    }

    public void loadFromExternalSource(List<ListEntry> entries) {
        Map<String, ListEntry> newBlacklist = new ConcurrentHashMap<String, ListEntry>();
        Map<String, ListEntry> newWhitelist = new ConcurrentHashMap<String, ListEntry>();

        for (ListEntry entry : entries) {
            if (!entry.isValid()) {
                continue;
            }
            String key = buildKey(entry.getEntryType(), entry.getValue());
            if (entry.getListType() == ListType.BLACKLIST) {
                newBlacklist.put(key, entry);
            } else {
                newWhitelist.put(key, entry);
            }
        }

        blacklistMap.clear();
        blacklistMap.putAll(newBlacklist);
        whitelistMap.clear();
        whitelistMap.putAll(newWhitelist);
        version.incrementAndGet();
    }

    public void startHotReload(long intervalSeconds, ListDataLoader loader) {
        this.hotReloadEnabled = true;
        this.reloadIntervalSeconds = intervalSeconds;
        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                try {
                    List<ListEntry> entries = loader.load();
                    if (entries != null) {
                        loadFromExternalSource(entries);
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

    public int getBlacklistSize() {
        return blacklistMap.size();
    }

    public int getWhitelistSize() {
        return whitelistMap.size();
    }

    private String buildKey(String entryType, String value) {
        return entryType + ":" + value;
    }

    public interface ListDataLoader {
        List<ListEntry> load();
    }
}
