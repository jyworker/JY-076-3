package com.iyzipay.riskengine;

import com.iyzipay.riskengine.list.EntryType;
import com.iyzipay.riskengine.list.ListEntry;
import com.iyzipay.riskengine.list.ListManager;
import com.iyzipay.riskengine.list.ListRepository;
import com.iyzipay.riskengine.list.ListType;
import com.iyzipay.riskengine.model.DeviceFingerprint;
import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;
import com.iyzipay.riskengine.model.RiskDecision;
import com.iyzipay.riskengine.model.RiskResult;
import com.iyzipay.riskengine.rule.AmountThresholdRule;
import com.iyzipay.riskengine.rule.DeviceRiskRule;
import com.iyzipay.riskengine.rule.RuleEngine;
import com.iyzipay.riskengine.rule.RuleRepository;
import com.iyzipay.riskengine.strategy.RiskStrategy;
import com.iyzipay.riskengine.strategy.StrategyEngine;
import com.iyzipay.riskengine.strategy.StrategyRepository;
import org.junit.Before;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RiskEngineTest {

    private RiskEngine riskEngine;

    @Before
    public void setUp() {
        riskEngine = RiskEngine.builder()
                .auditEnabled(false)
                .asyncAudit(false)
                .build();
    }

    @Test
    public void testRiskEngineBasicCreation() {
        assertNotNull(riskEngine);
        assertNotNull(riskEngine.getCache());
        assertNotNull(riskEngine.getListRepository());
        assertNotNull(riskEngine.getListManager());
        assertNotNull(riskEngine.getRuleRepository());
        assertNotNull(riskEngine.getRuleEngine());
        assertNotNull(riskEngine.getStrategyRepository());
        assertNotNull(riskEngine.getStrategyEngine());
        assertNotNull(riskEngine.getDeviceScorer());
    }

    @Test
    public void testDefaultStrategyApprove() {
        RiskContext context = new RiskContext();
        context.setAmount(new BigDecimal("100.00"));
        context.setCurrency("TRY");
        context.setBuyerId("user123");

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertNotNull(result.getRequestId());
        assertEquals(RiskDecision.APPROVE, result.getDecision());
        assertEquals(0, result.getTotalScore());
        assertEquals("VERY_LOW", result.getRiskLevel());
    }

    @Test
    public void testBlacklistRule() {
        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry entry = new ListEntry();
        entry.setListType(ListType.BLACKLIST);
        entry.setEntryType(EntryType.USER_ID.name());
        entry.setValue("bad_user");
        entry.setReason("高风险用户");
        entry.setRiskLevel(50);
        listRepository.addEntry(entry);

        RiskContext context = new RiskContext();
        context.setBuyerId("bad_user");

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertTrue(result.getTotalScore() > 0);
        assertFalse(result.getHitDetails().isEmpty());

        boolean foundBlacklistHit = false;
        for (HitDetail hit : result.getHitDetails()) {
            if ("LIST".equals(hit.getRuleType())) {
                foundBlacklistHit = true;
                assertTrue(hit.getDescription().contains("黑名单"));
                break;
            }
        }
        assertTrue("应该有黑名单命中", foundBlacklistHit);
    }

    @Test
    public void testWhitelistRule() {
        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry blacklistEntry = new ListEntry();
        blacklistEntry.setListType(ListType.BLACKLIST);
        blacklistEntry.setEntryType(EntryType.IP.name());
        blacklistEntry.setValue("192.168.1.100");
        blacklistEntry.setRiskLevel(100);
        listRepository.addEntry(blacklistEntry);

        ListEntry whitelistEntry = new ListEntry();
        whitelistEntry.setListType(ListType.WHITELIST);
        whitelistEntry.setEntryType(EntryType.USER_ID.name());
        whitelistEntry.setValue("trusted_user");
        listRepository.addEntry(whitelistEntry);

        RiskContext context = new RiskContext();
        context.setBuyerIp("192.168.1.100");
        context.setBuyerId("trusted_user");

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        boolean hasWhitelistHit = false;
        for (HitDetail hit : result.getHitDetails()) {
            if (hit.getScore() < 0) {
                hasWhitelistHit = true;
                break;
            }
        }
        assertTrue("应该有白名单命中（负分）", hasWhitelistHit);
    }

    @Test
    public void testAmountThresholdRule() {
        RuleRepository ruleRepository = riskEngine.getRuleRepository();

        AmountThresholdRule highAmountRule = new AmountThresholdRule();
        highAmountRule.setId("rule_high_amount");
        highAmountRule.setName("高额交易规则");
        highAmountRule.setScore(40);
        highAmountRule.setRuleType("AMOUNT");
        highAmountRule.setMaxAmount(new BigDecimal("5000.00"));
        ruleRepository.addRule(highAmountRule);

        StrategyRepository strategyRepository = riskEngine.getStrategyRepository();
        RiskStrategy strategy = strategyRepository.getDefaultStrategy();
        strategy.addRuleId("rule_high_amount");
        strategy.setRejectThreshold(80);

        RiskContext context = new RiskContext();
        context.setAmount(new BigDecimal("10000.00"));
        context.setCurrency("TRY");

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertTrue(result.getTotalScore() >= 40);

        boolean foundAmountHit = false;
        for (HitDetail hit : result.getHitDetails()) {
            if ("AMOUNT".equals(hit.getRuleType())) {
                foundAmountHit = true;
                assertEquals(40, hit.getScore());
                break;
            }
        }
        assertTrue("应该有金额规则命中", foundAmountHit);
    }

    @Test
    public void testDeviceFingerprintScoring() {
        RiskContext context = new RiskContext();
        DeviceFingerprint fingerprint = new DeviceFingerprint();
        fingerprint.setDeviceId("device_001");
        fingerprint.setIpAddress("192.168.1.1");
        fingerprint.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        fingerprint.setLastSeenTime(0);
        context.setDeviceFingerprint(fingerprint);

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertTrue("设备评分应该大于0", result.getTotalScore() > 0);

        boolean foundDeviceHit = false;
        for (HitDetail hit : result.getHitDetails()) {
            if ("DEVICE_SCORE".equals(hit.getRuleType())) {
                foundDeviceHit = true;
                break;
            }
        }
        assertTrue("应该有设备指纹评分命中", foundDeviceHit);
    }

    @Test
    public void testHeadlessBrowserDetection() {
        RiskContext context = new RiskContext();
        DeviceFingerprint fingerprint = new DeviceFingerprint();
        fingerprint.setDeviceId("device_headless");
        fingerprint.setUserAgent("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) HeadlessChrome/91.0.4472.114 Safari/537.36");
        fingerprint.setLastSeenTime(System.currentTimeMillis());
        context.setDeviceFingerprint(fingerprint);

        RiskResult result = riskEngine.evaluate(context);

        assertNotNull(result);
        assertTrue("无头浏览器应该有高风险分", result.getTotalScore() >= 40);
    }

    @Test
    public void testStrategyThresholds() {
        StrategyRepository strategyRepository = riskEngine.getStrategyRepository();
        RiskStrategy strategy = strategyRepository.getDefaultStrategy();
        strategy.setApproveThreshold(20);
        strategy.setReviewThreshold(50);
        strategy.setRejectThreshold(80);

        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry lowRiskEntry = new ListEntry();
        lowRiskEntry.setListType(ListType.BLACKLIST);
        lowRiskEntry.setEntryType(EntryType.IP.name());
        lowRiskEntry.setValue("10.0.0.1");
        lowRiskEntry.setRiskLevel(25);
        listRepository.addEntry(lowRiskEntry);

        RiskContext context1 = new RiskContext();
        context1.setBuyerIp("10.0.0.1");
        RiskResult result1 = riskEngine.evaluate(context1);
        assertEquals(RiskDecision.CHALLENGE, result1.getDecision());

        ListEntry midRiskEntry = new ListEntry();
        midRiskEntry.setListType(ListType.BLACKLIST);
        midRiskEntry.setEntryType(EntryType.IP.name());
        midRiskEntry.setValue("10.0.0.2");
        midRiskEntry.setRiskLevel(60);
        listRepository.addEntry(midRiskEntry);

        RiskContext context2 = new RiskContext();
        context2.setBuyerIp("10.0.0.2");
        RiskResult result2 = riskEngine.evaluate(context2);
        assertEquals(RiskDecision.REVIEW, result2.getDecision());

        ListEntry highRiskEntry = new ListEntry();
        highRiskEntry.setListType(ListType.BLACKLIST);
        highRiskEntry.setEntryType(EntryType.IP.name());
        highRiskEntry.setValue("10.0.0.3");
        highRiskEntry.setRiskLevel(90);
        listRepository.addEntry(highRiskEntry);

        RiskContext context3 = new RiskContext();
        context3.setBuyerIp("10.0.0.3");
        RiskResult result3 = riskEngine.evaluate(context3);
        assertEquals(RiskDecision.REJECT, result3.getDecision());
    }

    @Test
    public void testRuleHotReload() throws InterruptedException {
        RuleRepository ruleRepository = riskEngine.getRuleRepository();

        AmountThresholdRule rule1 = new AmountThresholdRule();
        rule1.setId("rule_test1");
        rule1.setName("测试规则1");
        rule1.setScore(30);
        rule1.setRuleType("AMOUNT");
        rule1.setMaxAmount(new BigDecimal("1000"));
        ruleRepository.addRule(rule1);

        long version1 = ruleRepository.getVersion();

        AmountThresholdRule rule2 = new AmountThresholdRule();
        rule2.setId("rule_test2");
        rule2.setName("测试规则2");
        rule2.setScore(50);
        rule2.setRuleType("AMOUNT");
        rule2.setMaxAmount(new BigDecimal("2000"));

        List<com.iyzipay.riskengine.rule.RiskRule> newRules = new ArrayList<com.iyzipay.riskengine.rule.RiskRule>();
        newRules.add(rule2);
        ruleRepository.loadRules(newRules);

        long version2 = ruleRepository.getVersion();

        assertTrue("版本号应该增加", version2 > version1);
        assertEquals("应该只有1条规则", 1, ruleRepository.getRuleCount());
        assertNull("旧规则应该被移除", ruleRepository.getRule("rule_test1"));
        assertNotNull("新规则应该存在", ruleRepository.getRule("rule_test2"));
    }

    @Test
    public void testListHotReload() {
        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry entry1 = new ListEntry();
        entry1.setListType(ListType.BLACKLIST);
        entry1.setEntryType(EntryType.IP.name());
        entry1.setValue("1.1.1.1");
        listRepository.addEntry(entry1);

        long version1 = listRepository.getVersion();

        ListEntry entry2 = new ListEntry();
        entry2.setListType(ListType.BLACKLIST);
        entry2.setEntryType(EntryType.IP.name());
        entry2.setValue("2.2.2.2");

        List<ListEntry> newEntries = new ArrayList<ListEntry>();
        newEntries.add(entry2);
        listRepository.loadFromExternalSource(newEntries);

        long version2 = listRepository.getVersion();

        assertTrue("版本号应该增加", version2 > version1);
        assertFalse("旧黑名单条目应该被移除", listRepository.isBlacklisted(EntryType.IP.name(), "1.1.1.1"));
        assertTrue("新黑名单条目应该存在", listRepository.isBlacklisted(EntryType.IP.name(), "2.2.2.2"));
    }

    @Test
    public void testEngineStats() {
        RiskContext context = new RiskContext();
        context.setAmount(new BigDecimal("100.00"));

        for (int i = 0; i < 5; i++) {
            riskEngine.evaluate(context);
        }

        RiskEngine.EngineStats stats = riskEngine.getStats();

        assertNotNull(stats);
        assertEquals(5, stats.getTotalRequests());
        assertTrue(stats.getAvgLatencyMs() >= 0);
        assertTrue(stats.getRejectRate() >= 0);
    }

    @Test
    public void testCacheFunctionality() {
        com.iyzipay.riskengine.cache.RiskCache cache = riskEngine.getCache();

        cache.put("test_key", "test_value");
        assertTrue(cache.containsKey("test_key"));
        assertEquals("test_value", cache.get("test_key"));

        cache.remove("test_key");
        assertFalse(cache.containsKey("test_key"));
        assertNull(cache.get("test_key"));

        cache.put("temp_key", "temp_value", 1, java.util.concurrent.TimeUnit.SECONDS);
        assertNotNull(cache.get("temp_key"));
    }

    @Test
    public void testMultipleScenes() {
        StrategyRepository strategyRepository = riskEngine.getStrategyRepository();

        RiskStrategy checkoutStrategy = new RiskStrategy();
        checkoutStrategy.setId("strategy_checkout");
        checkoutStrategy.setName("收银台策略");
        checkoutStrategy.setScene("CHECKOUT_FORM");
        checkoutStrategy.setEnabled(true);
        checkoutStrategy.setPriority(10);
        checkoutStrategy.setRejectThreshold(70);
        strategyRepository.addStrategy(checkoutStrategy);

        RiskStrategy threedsStrategy = new RiskStrategy();
        threedsStrategy.setId("strategy_threeds");
        threedsStrategy.setName("3DS策略");
        threedsStrategy.setScene("THREEDS_PAYMENT");
        threedsStrategy.setEnabled(true);
        threedsStrategy.setPriority(10);
        threedsStrategy.setRejectThreshold(60);
        strategyRepository.addStrategy(threedsStrategy);

        ListRepository listRepository = riskEngine.getListRepository();
        ListEntry entry = new ListEntry();
        entry.setListType(ListType.BLACKLIST);
        entry.setEntryType(EntryType.IP.name());
        entry.setValue("10.0.0.5");
        entry.setRiskLevel(75);
        listRepository.addEntry(entry);

        RiskContext checkoutContext = new RiskContext();
        checkoutContext.setPaymentScene("CHECKOUT_FORM");
        checkoutContext.setBuyerIp("10.0.0.5");
        RiskResult checkoutResult = riskEngine.evaluate(checkoutContext);
        assertEquals("strategy_checkout", checkoutResult.getAppliedStrategyId());
        assertEquals(RiskDecision.REJECT, checkoutResult.getDecision());

        RiskContext threedsContext = new RiskContext();
        threedsContext.setPaymentScene("THREEDS_PAYMENT");
        threedsContext.setBuyerIp("10.0.0.5");
        RiskResult threedsResult = riskEngine.evaluate(threedsContext);
        assertEquals("strategy_threeds", threedsResult.getAppliedStrategyId());
        assertEquals(RiskDecision.REJECT, threedsResult.getDecision());
    }

    @Test
    public void testRiskContextWithAllFields() {
        RiskContext context = new RiskContext();
        context.setRequestId("req_test_001");
        context.setConversationId("conv_test_001");
        context.setMerchantId("merchant_001");
        context.setPaymentScene("TEST_SCENE");
        context.setAmount(new BigDecimal("999.99"));
        context.setCurrency("USD");
        context.setBuyerId("buyer_001");
        context.setBuyerEmail("test@example.com");
        context.setBuyerPhone("+8613800138000");
        context.setBuyerIp("192.168.1.1");
        context.setCardNumber("411111******1111");
        context.setCardToken("card_token_001");
        context.setCardUserKey("user_key_001");
        context.setBasketId("basket_001");
        context.addAdditionalData("testKey", "testValue");

        assertNotNull(context.getRequestId());
        assertEquals("conv_test_001", context.getConversationId());
        assertEquals(new BigDecimal("999.99"), context.getAmount());
        assertEquals("testValue", context.getAdditionalData().get("testKey"));
    }

    @Test
    public void testHitDetailConstruction() {
        HitDetail hit = new HitDetail("rule_001", "测试规则", 50, "测试描述");
        hit.setRuleType("TEST");
        hit.setStrategyId("strategy_001");
        hit.setStrategyName("测试策略");
        hit.addHitData("key1", "value1");
        hit.addHitData("key2", 123);

        assertEquals("rule_001", hit.getRuleId());
        assertEquals("测试规则", hit.getRuleName());
        assertEquals(50, hit.getScore());
        assertEquals("测试描述", hit.getDescription());
        assertEquals("TEST", hit.getRuleType());
        assertEquals("strategy_001", hit.getStrategyId());
        assertEquals("value1", hit.getHitData().get("key1"));
        assertEquals(123, hit.getHitData().get("key2"));
        assertTrue(hit.getHitTime() > 0);
    }

    @Test
    public void testDeviceFingerprintModel() {
        DeviceFingerprint fingerprint = new DeviceFingerprint();
        fingerprint.setFingerprintId("fp_001");
        fingerprint.setIpAddress("192.168.1.1");
        fingerprint.setUserAgent("Mozilla/5.0");
        fingerprint.setDeviceId("device_001");
        fingerprint.setDeviceType("desktop");
        fingerprint.setOs("Windows");
        fingerprint.setOsVersion("10");
        fingerprint.setBrowser("Chrome");
        fingerprint.setBrowserVersion("91.0");
        fingerprint.setLanguage("zh-CN");
        fingerprint.setTimezone("Asia/Shanghai");
        fingerprint.setScreenWidth(1920);
        fingerprint.setScreenHeight(1080);
        fingerprint.setCookieEnabled(true);
        fingerprint.setJavascriptEnabled(true);
        fingerprint.setCanvasFingerprint("canvas_hash");
        fingerprint.setWebglFingerprint("webgl_hash");
        fingerprint.setRiskScore(30);
        fingerprint.addAttribute("customKey", "customValue");

        assertEquals("fp_001", fingerprint.getFingerprintId());
        assertEquals("192.168.1.1", fingerprint.getIpAddress());
        assertEquals(1920, fingerprint.getScreenWidth());
        assertTrue(fingerprint.isCookieEnabled());
        assertEquals("canvas_hash", fingerprint.getCanvasFingerprint());
        assertEquals(30, fingerprint.getRiskScore());
        assertEquals("customValue", fingerprint.getAdditionalAttributes().get("customKey"));
    }

    @Test
    public void testListManagerCheckAllDimensions() {
        ListRepository listRepository = riskEngine.getListRepository();

        ListEntry ipBlack = new ListEntry(ListType.BLACKLIST, EntryType.IP.name(), "1.2.3.4");
        listRepository.addEntry(ipBlack);

        ListEntry cardBlack = new ListEntry(ListType.BLACKLIST, EntryType.CARD_TOKEN.name(), "card_token_bad");
        listRepository.addEntry(cardBlack);

        ListEntry emailBlack = new ListEntry(ListType.BLACKLIST, EntryType.EMAIL.name(), "bad@example.com");
        listRepository.addEntry(emailBlack);

        ListEntry phoneBlack = new ListEntry(ListType.BLACKLIST, EntryType.PHONE.name(), "13800138000");
        listRepository.addEntry(phoneBlack);

        ListEntry deviceBlack = new ListEntry(ListType.BLACKLIST, EntryType.DEVICE_ID.name(), "bad_device");
        listRepository.addEntry(deviceBlack);

        RiskContext context = new RiskContext();
        context.setBuyerIp("1.2.3.4");
        context.setCardToken("card_token_bad");
        context.setBuyerEmail("bad@example.com");
        context.setBuyerPhone("13800138000");
        DeviceFingerprint fp = new DeviceFingerprint();
        fp.setDeviceId("bad_device");
        context.setDeviceFingerprint(fp);

        ListManager listManager = riskEngine.getListManager();
        List<HitDetail> hits = listManager.checkLists(context);

        assertEquals(5, hits.size());
    }

    @Test
    public void testRiskResultHitDetails() {
        RiskResult result = new RiskResult();
        result.setRequestId("req_001");
        result.setConversationId("conv_001");

        HitDetail hit1 = new HitDetail("rule1", "规则1", 30, "命中规则1");
        HitDetail hit2 = new HitDetail("rule2", "规则2", 20, "命中规则2");

        result.addHitDetail(hit1);
        result.addHitDetail(hit2);

        assertEquals(2, result.getHitDetails().size());
        assertEquals(50, result.getTotalScore());
        assertEquals("req_001", result.getRequestId());
    }

    @Test
    public void testStrategyCalculateDecision() {
        RiskStrategy strategy = new RiskStrategy();
        strategy.setApproveThreshold(20);
        strategy.setReviewThreshold(50);
        strategy.setRejectThreshold(80);

        assertEquals(RiskDecision.APPROVE, strategy.calculateDecision(10));
        assertEquals(RiskDecision.CHALLENGE, strategy.calculateDecision(30));
        assertEquals(RiskDecision.REVIEW, strategy.calculateDecision(60));
        assertEquals(RiskDecision.REJECT, strategy.calculateDecision(90));
    }

    @Test
    public void testStrategyRiskLevel() {
        RiskStrategy strategy = new RiskStrategy();
        strategy.setApproveThreshold(20);
        strategy.setReviewThreshold(50);
        strategy.setRejectThreshold(80);

        assertEquals("VERY_LOW", strategy.calculateRiskLevel(10));
        assertEquals("LOW", strategy.calculateRiskLevel(30));
        assertEquals("MEDIUM", strategy.calculateRiskLevel(60));
        assertEquals("HIGH", strategy.calculateRiskLevel(90));
    }
}
