package com.iyzipay.riskengine.score;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskResult;

import java.util.List;

public class ScoreCalculator {
    private int baseScore;
    private int maxScore;
    private int minScore;

    public ScoreCalculator() {
        this.baseScore = 0;
        this.maxScore = 100;
        this.minScore = -50;
    }

    public int calculateTotalScore(List<HitDetail> hitDetails) {
        int totalScore = baseScore;

        if (hitDetails != null) {
            for (HitDetail hit : hitDetails) {
                totalScore += hit.getScore();
            }
        }

        return Math.max(minScore, Math.min(maxScore, totalScore));
    }

    public int calculateRiskLevelScore(RiskResult result) {
        int totalScore = result.getTotalScore();

        if (totalScore >= 80) {
            return 4;
        } else if (totalScore >= 60) {
            return 3;
        } else if (totalScore >= 30) {
            return 2;
        } else if (totalScore >= 10) {
            return 1;
        }
        return 0;
    }

    public String getRiskLevelLabel(int score) {
        if (score >= 80) {
            return "极高风险";
        } else if (score >= 60) {
            return "高风险";
        } else if (score >= 30) {
            return "中风险";
        } else if (score >= 10) {
            return "低风险";
        }
        return "极低风险";
    }

    public int getBaseScore() {
        return baseScore;
    }

    public void setBaseScore(int baseScore) {
        this.baseScore = baseScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    public int getMinScore() {
        return minScore;
    }

    public void setMinScore(int minScore) {
        this.minScore = minScore;
    }
}
