package com.iyzipay.riskengine.audit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemorySnapshotStore implements SnapshotStore {
    private final Map<String, RiskSnapshot> snapshotMap;
    private final Map<String, List<RiskSnapshot>> snapshotsByRequestId;
    private final Map<String, List<RiskSnapshot>> snapshotsByConversationId;
    private final List<RiskSnapshot> allSnapshots;
    private final int maxSize;

    public InMemorySnapshotStore() {
        this(10000);
    }

    public InMemorySnapshotStore(int maxSize) {
        this.maxSize = maxSize;
        this.snapshotMap = new ConcurrentHashMap<String, RiskSnapshot>();
        this.snapshotsByRequestId = new ConcurrentHashMap<String, List<RiskSnapshot>>();
        this.snapshotsByConversationId = new ConcurrentHashMap<String, List<RiskSnapshot>>();
        this.allSnapshots = new CopyOnWriteArrayList<RiskSnapshot>();
    }

    @Override
    public void save(RiskSnapshot snapshot) {
        if (snapshot == null || snapshot.getSnapshotId() == null) {
            return;
        }

        snapshotMap.put(snapshot.getSnapshotId(), snapshot);

        if (snapshot.getRequestId() != null) {
            List<RiskSnapshot> list = snapshotsByRequestId.get(snapshot.getRequestId());
            if (list == null) {
                list = new CopyOnWriteArrayList<RiskSnapshot>();
                snapshotsByRequestId.put(snapshot.getRequestId(), list);
            }
            list.add(snapshot);
        }

        if (snapshot.getConversationId() != null) {
            List<RiskSnapshot> list = snapshotsByConversationId.get(snapshot.getConversationId());
            if (list == null) {
                list = new CopyOnWriteArrayList<RiskSnapshot>();
                snapshotsByConversationId.put(snapshot.getConversationId(), list);
            }
            list.add(snapshot);
        }

        allSnapshots.add(snapshot);

        if (allSnapshots.size() > maxSize) {
            trimOldSnapshots();
        }
    }

    @Override
    public RiskSnapshot get(String snapshotId) {
        return snapshotMap.get(snapshotId);
    }

    @Override
    public List<RiskSnapshot> getByRequestId(String requestId) {
        List<RiskSnapshot> list = snapshotsByRequestId.get(requestId);
        return list != null ? new ArrayList<RiskSnapshot>(list) : new ArrayList<RiskSnapshot>();
    }

    @Override
    public List<RiskSnapshot> getByConversationId(String conversationId) {
        List<RiskSnapshot> list = snapshotsByConversationId.get(conversationId);
        return list != null ? new ArrayList<RiskSnapshot>(list) : new ArrayList<RiskSnapshot>();
    }

    @Override
    public List<RiskSnapshot> getByTimeRange(long startTime, long endTime) {
        List<RiskSnapshot> result = new ArrayList<RiskSnapshot>();
        for (RiskSnapshot snapshot : allSnapshots) {
            if (snapshot.getCreateTime() >= startTime && snapshot.getCreateTime() <= endTime) {
                result.add(snapshot);
            }
        }
        return result;
    }

    @Override
    public List<RiskSnapshot> getByDecision(String decision, long startTime, long endTime) {
        List<RiskSnapshot> result = new ArrayList<RiskSnapshot>();
        for (RiskSnapshot snapshot : allSnapshots) {
            if (snapshot.getCreateTime() >= startTime && snapshot.getCreateTime() <= endTime
                    && snapshot.getResult() != null
                    && snapshot.getResult().getDecision() != null
                    && snapshot.getResult().getDecision().name().equals(decision)) {
                result.add(snapshot);
            }
        }
        return result;
    }

    @Override
    public long count() {
        return snapshotMap.size();
    }

    private void trimOldSnapshots() {
        int toRemove = allSnapshots.size() - maxSize;
        if (toRemove > 0) {
            for (int i = 0; i < toRemove && i < allSnapshots.size(); i++) {
                RiskSnapshot old = allSnapshots.get(i);
                snapshotMap.remove(old.getSnapshotId());
                if (old.getRequestId() != null) {
                    List<RiskSnapshot> list = snapshotsByRequestId.get(old.getRequestId());
                    if (list != null) {
                        list.remove(old);
                    }
                }
                if (old.getConversationId() != null) {
                    List<RiskSnapshot> list = snapshotsByConversationId.get(old.getConversationId());
                    if (list != null) {
                        list.remove(old);
                    }
                }
            }
            allSnapshots.subList(0, toRemove).clear();
        }
    }
}
