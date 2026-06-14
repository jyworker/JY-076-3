package com.iyzipay.riskengine.score;

import com.iyzipay.riskengine.model.DeviceFingerprint;

public class DeviceFingerprintScorer {
    private int ipProxyScore;
    private int newDeviceScore;
    private int highVelocityScore;
    private int canvasMismatchScore;
    private int webglMismatchScore;
    private int headlessBrowserScore;
    private int languageMismatchScore;
    private int timezoneMismatchScore;

    public DeviceFingerprintScorer() {
        this.ipProxyScore = 30;
        this.newDeviceScore = 10;
        this.highVelocityScore = 25;
        this.canvasMismatchScore = 20;
        this.webglMismatchScore = 20;
        this.headlessBrowserScore = 40;
        this.languageMismatchScore = 10;
        this.timezoneMismatchScore = 10;
    }

    public int calculateScore(DeviceFingerprint fingerprint) {
        if (fingerprint == null) {
            return 0;
        }

        int totalScore = 0;

        if (isProxyIp(fingerprint)) {
            totalScore += ipProxyScore;
        }

        if (isNewDevice(fingerprint)) {
            totalScore += newDeviceScore;
        }

        if (isHighVelocity(fingerprint)) {
            totalScore += highVelocityScore;
        }

        if (isHeadlessBrowser(fingerprint)) {
            totalScore += headlessBrowserScore;
        }

        if (hasLanguageMismatch(fingerprint)) {
            totalScore += languageMismatchScore;
        }

        if (hasTimezoneMismatch(fingerprint)) {
            totalScore += timezoneMismatchScore;
        }

        if (fingerprint.getAdditionalAttributes() != null) {
            if (fingerprint.getAdditionalAttributes().containsKey("canvasMismatch")
                    && Boolean.TRUE.equals(fingerprint.getAdditionalAttributes().get("canvasMismatch"))) {
                totalScore += canvasMismatchScore;
            }
            if (fingerprint.getAdditionalAttributes().containsKey("webglMismatch")
                    && Boolean.TRUE.equals(fingerprint.getAdditionalAttributes().get("webglMismatch"))) {
                totalScore += webglMismatchScore;
            }
        }

        return Math.min(totalScore, 100);
    }

    private boolean isProxyIp(DeviceFingerprint fingerprint) {
        if (fingerprint.getAdditionalAttributes() == null) {
            return false;
        }
        Object isProxy = fingerprint.getAdditionalAttributes().get("isProxy");
        return Boolean.TRUE.equals(isProxy);
    }

    private boolean isNewDevice(DeviceFingerprint fingerprint) {
        return fingerprint.getLastSeenTime() == 0;
    }

    private boolean isHighVelocity(DeviceFingerprint fingerprint) {
        if (fingerprint.getAdditionalAttributes() == null) {
            return false;
        }
        Object velocity = fingerprint.getAdditionalAttributes().get("velocity");
        if (velocity instanceof Number) {
            return ((Number) velocity).doubleValue() > 5.0;
        }
        return false;
    }

    private boolean isHeadlessBrowser(DeviceFingerprint fingerprint) {
        if (fingerprint.getUserAgent() == null) {
            return false;
        }
        String ua = fingerprint.getUserAgent().toLowerCase();
        return ua.contains("headless") || ua.contains("phantomjs")
                || ua.contains("selenium") || ua.contains("webdriver");
    }

    private boolean hasLanguageMismatch(DeviceFingerprint fingerprint) {
        if (fingerprint.getAdditionalAttributes() == null) {
            return false;
        }
        Object mismatch = fingerprint.getAdditionalAttributes().get("languageMismatch");
        return Boolean.TRUE.equals(mismatch);
    }

    private boolean hasTimezoneMismatch(DeviceFingerprint fingerprint) {
        if (fingerprint.getAdditionalAttributes() == null) {
            return false;
        }
        Object mismatch = fingerprint.getAdditionalAttributes().get("timezoneMismatch");
        return Boolean.TRUE.equals(mismatch);
    }

    public int getIpProxyScore() {
        return ipProxyScore;
    }

    public void setIpProxyScore(int ipProxyScore) {
        this.ipProxyScore = ipProxyScore;
    }

    public int getNewDeviceScore() {
        return newDeviceScore;
    }

    public void setNewDeviceScore(int newDeviceScore) {
        this.newDeviceScore = newDeviceScore;
    }

    public int getHighVelocityScore() {
        return highVelocityScore;
    }

    public void setHighVelocityScore(int highVelocityScore) {
        this.highVelocityScore = highVelocityScore;
    }

    public int getCanvasMismatchScore() {
        return canvasMismatchScore;
    }

    public void setCanvasMismatchScore(int canvasMismatchScore) {
        this.canvasMismatchScore = canvasMismatchScore;
    }

    public int getWebglMismatchScore() {
        return webglMismatchScore;
    }

    public void setWebglMismatchScore(int webglMismatchScore) {
        this.webglMismatchScore = webglMismatchScore;
    }

    public int getHeadlessBrowserScore() {
        return headlessBrowserScore;
    }

    public void setHeadlessBrowserScore(int headlessBrowserScore) {
        this.headlessBrowserScore = headlessBrowserScore;
    }

    public int getLanguageMismatchScore() {
        return languageMismatchScore;
    }

    public void setLanguageMismatchScore(int languageMismatchScore) {
        this.languageMismatchScore = languageMismatchScore;
    }

    public int getTimezoneMismatchScore() {
        return timezoneMismatchScore;
    }

    public void setTimezoneMismatchScore(int timezoneMismatchScore) {
        this.timezoneMismatchScore = timezoneMismatchScore;
    }
}
