package com.iyzipay.riskengine.rule;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

import java.io.Serializable;

public interface RiskRule extends Serializable {
    String getId();

    String getName();

    String getDescription();

    int getScore();

    String getRuleType();

    boolean isEnabled();

    void setEnabled(boolean enabled);

    HitDetail evaluate(RiskContext context);
}
