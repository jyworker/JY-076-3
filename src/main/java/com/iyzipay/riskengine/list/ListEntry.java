package com.iyzipay.riskengine.list;

import java.io.Serializable;

public class ListEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private ListType listType;
    private String entryType;
    private String value;
    private String reason;
    private long createTime;
    private long expireTime;
    private boolean active;
    private String source;
    private int riskLevel;

    public ListEntry() {
        this.createTime = System.currentTimeMillis();
        this.active = true;
    }

    public ListEntry(ListType listType, String entryType, String value) {
        this();
        this.listType = listType;
        this.entryType = entryType;
        this.value = value;
    }

    public boolean isExpired() {
        return expireTime > 0 && System.currentTimeMillis() > expireTime;
    }

    public boolean isValid() {
        return active && !isExpired();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ListType getListType() {
        return listType;
    }

    public void setListType(ListType listType) {
        this.listType = listType;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public int getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(int riskLevel) {
        this.riskLevel = riskLevel;
    }
}
