package com.iyzipay.riskengine;

import com.iyzipay.riskengine.audit.AuditService;
import com.iyzipay.riskengine.audit.InMemorySnapshotStore;
import com.iyzipay.riskengine.audit.ReplayService;
import com.iyzipay.riskengine.audit.RiskSnapshot;
import com.iyzipay.riskengine.audit.SnapshotStore;
import com.iyzipay.riskengine.list.EntryType;
import com.iyzipay.riskengine.list.ListEntry;
import com.iyzipay.riskengine.list.ListRepository;
import com.iyzipay.riskengine.list.ListType;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.rule.AmountThresholdRule;
import com.iyzipay.riskengine.rule.RuleRepository;
import com.iyzipay.riskengine.strategy.RiskStrategy;
import com.iyzipay.riskengine.strategy.StrategyRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;

import static org.junit.Assert.*;

public class AuditAndReplayTest {

    private RiskEngine riskEngine;
    private SnapshotStore snapshotStore;
    private AuditService auditService;
    private ReplayService replayService;

    @Before
    public void setUp() {
        snapshotStore = new InMemorySnapshotStore();

        riskEngine = RiskEngine.builder()
                .snapshotStore(snapshotStore)
                .auditEnabled(true)
                .asyncAudit(false)
                .build();

        auditService = riskEngine.getAuditService();
        replayService = riskEngine.getReplayService();
    }

    @Test
    public void testAuditSnapshotCreation() {
        RiskContext context = new RiskContext();
        context.setConversationId("conv_audit_001");
        context.setAmount(new BigDecimal("500.00"));
        context.setBuyerId("user_audit_001");

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertTrue("应该有快照生成", snapshotStore.count() > 0);
    }

    @Test
    public void testSnapshotRetrieval() {
        RiskContext context = new RiskContext();
        context.setConversationId("conv_audit_002");
        context.setAmount(new BigDecimal("500.00"));
        context.setBuyerId("user_audit_002");

        RiskResult result = riskEngine.evaluate(context);
        String requestId = result.getRequestId();

        RiskSnapshot snapshot = null;
        for (RiskSnapshot s : snapshotStore.getByRequestId(requestId)) {
            snapshot = s;
            break;
        }

        assertNotNull("应该能通过requestId找到快照", snapshot);
        assertNotNull(snapshot.getContext());
        assertNotNull(snapshot.getResult());
        assertEquals(requestId, snapshot.getRequestId());
        assertEquals("conv_audit_002", snapshot.getConversationId());
    }

    @Test
    public void testSnapshotByConversationId() {
        String convId = "conv_replay_003";

        RiskContext context1 = new RiskContext();
        context1.setConversationId(convId);
        context1.setAmount(new BigDecimal("100.00"));
        riskEngine.evaluate(context1);

        RiskContext context2 = new RiskContext();
        context2.setConversationId(convId);
        context2.setAmount(new BigDecimal("200.00"));
        riskEngine.evaluate(context2);

        java.util.List<RiskSnapshot> snapshots = snapshotStore.getByConversationId(convId);
        assertEquals("应该有2个快照", 2, snapshots.size());
    }

    @Test
    public void testReplayService() {
        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry entry = new ListEntry();
        entry.setListType(ListType.BLACKLIST);
        entry.setEntryType(EntryType.USER_ID.name());
        entry.setValue("user_replay_001");
        entry.setRiskLevel(30);
        listRepository.addEntry(entry);

        RiskContext context = new RiskContext();
        context.setConversationId("conv_replay_001");
        context.setBuyerId("user_replay_001");
        context.setAmount(new BigDecimal("100.00"));

        RiskResult originalResult = riskEngine.evaluate(context);
        String requestId = originalResult.getRequestId();

        RiskSnapshot snapshot = null;
        for (RiskSnapshot s : snapshotStore.getByRequestId(requestId)) {
            snapshot = s;
            break;
        }

        assertNotNull(snapshot);

        ReplayService.ReplayResult replayResult = replayService.replay(snapshot);

        assertNotNull(replayResult);
        assertNotNull(replayResult.getOriginalResult());
        assertNotNull(replayResult.getNewResult());
        assertEquals("决策应该相同（规则未变）",
                originalResult.getDecision(), replayResult.getNewResult().getDecision());
        assertFalse("决策不应该改变", replayResult.isDecisionChanged());
    }

    @Test
    public void testReplayWithRuleChange() {
        RiskContext context = new RiskContext();
        context.setConversationId("conv_replay_002");
        context.setAmount(new BigDecimal("1000.00"));

        RiskResult originalResult = riskEngine.evaluate(context);
        String requestId = originalResult.getRequestId();

        assertEquals(0, originalResult.getTotalScore());

        RuleRepository ruleRepository = riskEngine.getRuleRepository();
        AmountThresholdRule highAmountRule = new AmountThresholdRule();
        highAmountRule.setId("rule_replay_high_amount");
        highAmountRule.setName("高额交易规则");
        highAmountRule.setScore(50);
        highAmountRule.setRuleType("AMOUNT");
        highAmountRule.setMaxAmount(new BigDecimal("500.00"));
        ruleRepository.addRule(highAmountRule);

        StrategyRepository strategyRepository = riskEngine.getStrategyRepository();
        RiskStrategy strategy = strategyRepository.getDefaultStrategy();
        strategy.addRuleId("rule_replay_high_amount");

        RiskSnapshot snapshot = null;
        for (RiskSnapshot s : snapshotStore.getByRequestId(requestId)) {
            snapshot = s;
            break;
        }

        assertNotNull(snapshot);

        ReplayService.ReplayResult replayResult = replayService.replay(snapshot);

        assertNotNull(replayResult);
        assertTrue("新结果分数应该更高", replayResult.getNewResult().getTotalScore()
                > replayResult.getOriginalResult().getTotalScore());
        assertTrue("决策可能改变", replayResult.getScoreDiff() > 0);
    }

    @Test
    public void testAuditDisabled() {
        RiskEngine engineNoAudit = RiskEngine.builder()
                .auditEnabled(false)
                .asyncAudit(false)
                .build();

        SnapshotStore store = engineNoAudit.getSnapshotStore();

        RiskContext context = new RiskContext();
        context.setAmount(new BigDecimal("100.00"));
        engineNoAudit.evaluate(context);

        assertEquals("审计禁用时不应该有快照", 0, store.count());
    }

    @Test
    public void testInMemorySnapshotStoreSizeLimit() {
        InMemorySnapshotStore smallStore = new InMemorySnapshotStore(5);

        for (int i = 0; i < 10; i++) {
            RiskSnapshot snapshot = new RiskSnapshot();
            snapshot.setSnapshotId("snap_" + i);
            snapshot.setRequestId("req_" + i);
            smallStore.save(snapshot);
        }

        assertEquals("应该只保留最后5条", 5, smallStore.count());
    }

    @Test
    public void testReplaySummary() {
        ListRepository listRepository = riskEngine.getListRepository();

        for (int i = 0; i < 5; i++) {
            RiskContext context = new RiskContext();
            context.setConversationId("conv_summary_" + i);
            context.setAmount(new BigDecimal("100.00").multiply(new BigDecimal(i + 1)));
            riskEngine.evaluate(context);
        }

        long now = System.currentTimeMillis();
        long oneHourAgo = now - 3600000;

        ReplayService.ReplaySummary summary = replayService.replaySummaryByTimeRange(oneHourAgo, now);

        assertNotNull(summary);
        assertEquals("应该有5个请求", 5, summary.getTotalCount());
    }

    @Test
    public void testSnapshotContainsAllVersions() {
        RiskContext context = new RiskContext();
        context.setConversationId("conv_versions_001");
        context.setAmount(new BigDecimal("100.00"));

        RiskResult result = riskEngine.evaluate(context);
        String requestId = result.getRequestId();

        RiskSnapshot snapshot = null;
        for (RiskSnapshot s : snapshotStore.getByRequestId(requestId)) {
            snapshot = s;
            break;
        }

        assertNotNull(snapshot);
        assertNotNull(snapshot.getRuleVersions());
        assertNotNull(snapshot.getListVersions());
        assertTrue(snapshot.getStrategyVersion() >= 0);
        assertNotNull(snapshot.getEngineVersion());
        assertNotNull(snapshot.getNodeId());
    }

    @Test
    public void testAuditServiceEnabledToggle() {
        auditService.setEnabled(false);

        RiskContext context = new RiskContext();
        context.setConversationId("conv_toggle_001");
        context.setAmount(new BigDecimal("100.00"));
        riskEngine.evaluate(context);

        long countAfterDisable = snapshotStore.count();

        auditService.setEnabled(true);

        RiskContext context2 = new RiskContext();
        context2.setConversationId("conv_toggle_002");
        context2.setAmount(new BigDecimal("200.00"));
        riskEngine.evaluate(context2);

        long countAfterEnable = snapshotStore.count();

        assertTrue("启用后应该有更多快照", countAfterEnable > countAfterDisable);
    }
}
