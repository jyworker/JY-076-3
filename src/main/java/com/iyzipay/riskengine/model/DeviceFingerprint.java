package com.iyzipay.riskengine.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class DeviceFingerprint implements Serializable {
    private static final long serialVersionUID = 1L;

    private String fingerprintId;
    private String ipAddress;
    private String userAgent;
    private String deviceId;
    private String deviceType;
    private String os;
    private String osVersion;
    private String browser;
    private String browserVersion;
    private String language;
    private String timezone;
    private int screenWidth;
    private int screenHeight;
    private boolean cookieEnabled;
    private boolean javascriptEnabled;
    private String canvasFingerprint;
    private String webglFingerprint;
    private Map<String, Object> additionalAttributes;
    private long lastSeenTime;
    private int riskScore;

    public DeviceFingerprint() {
        this.additionalAttributes = new HashMap<String, Object>();
    }

    public String getFingerprintId() {
        return fingerprintId;
    }

    public void setFingerprintId(String fingerprintId) {
        this.fingerprintId = fingerprintId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getBrowserVersion() {
        return browserVersion;
    }

    public void setBrowserVersion(String browserVersion) {
        this.browserVersion = browserVersion;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public void setScreenWidth(int screenWidth) {
        this.screenWidth = screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public void setScreenHeight(int screenHeight) {
        this.screenHeight = screenHeight;
    }

    public boolean isCookieEnabled() {
        return cookieEnabled;
    }

    public void setCookieEnabled(boolean cookieEnabled) {
        this.cookieEnabled = cookieEnabled;
    }

    public boolean isJavascriptEnabled() {
        return javascriptEnabled;
    }

    public void setJavascriptEnabled(boolean javascriptEnabled) {
        this.javascriptEnabled = javascriptEnabled;
    }

    public String getCanvasFingerprint() {
        return canvasFingerprint;
    }

    public void setCanvasFingerprint(String canvasFingerprint) {
        this.canvasFingerprint = canvasFingerprint;
    }

    public String getWebglFingerprint() {
        return webglFingerprint;
    }

    public void setWebglFingerprint(String webglFingerprint) {
        this.webglFingerprint = webglFingerprint;
    }

    public Map<String, Object> getAdditionalAttributes() {
        return additionalAttributes;
    }

    public void setAdditionalAttributes(Map<String, Object> additionalAttributes) {
        this.additionalAttributes = additionalAttributes;
    }

    public void addAttribute(String key, Object value) {
        this.additionalAttributes.put(key, value);
    }

    public long getLastSeenTime() {
        return lastSeenTime;
    }

    public void setLastSeenTime(long lastSeenTime) {
        this.lastSeenTime = lastSeenTime;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }
}
