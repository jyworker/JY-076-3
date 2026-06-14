package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

public abstract class AbstractRiskRule implements RiskRule {
    private static final long serialVersionUID = 1L;

    protected String id;
    protected String name;
    protected String description;
    protected int score;
    protected String ruleType;
    protected boolean enabled;

    public AbstractRiskRule() {
        this.enabled = true;
    }

    public AbstractRiskRule(String id, String name, int score) {
        this.id = id;
        this.name = name;
        this.score = score;
        this.enabled = true;
    }

    protected HitDetail createHitDetail(RiskContext context, String description) {
        HitDetail hit = new HitDetail();
        hit.setRuleId(id);
        hit.setRuleName(name);
        hit.setRuleType(ruleType);
        hit.setScore(score);
        hit.setDescription(description);
        hit.addHitData("ruleId", id);
        hit.addHitData("ruleName", name);
        hit.addHitData("ruleType", ruleType);
        return hit;
    }

    @Override
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    @Override
    public String getRuleType() {
        return ruleType;
    }

    public void setRuleType(String ruleType) {
        this.ruleType = ruleType;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
