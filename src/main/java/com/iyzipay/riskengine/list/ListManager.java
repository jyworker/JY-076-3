package com.iyzipay.riskengine.list;

import com.iyzipay.riskengine.model.HitDetail;
import com.iyzipay.riskengine.model.RiskContext;

import java.util.ArrayList;
import java.util.List;

public class ListManager {
    private final ListRepository listRepository;
    private int defaultBlacklistScore;
    private int defaultWhitelistScore;

    public ListManager(ListRepository listRepository) {
        this.listRepository = listRepository;
        this.defaultBlacklistScore = 100;
        this.defaultWhitelistScore = -50;
    }

    public List<HitDetail> checkLists(RiskContext context) {
        List<HitDetail> hitDetails = new ArrayList<HitDetail>();

        if (context.getBuyerIp() != null) {
            HitDetail hit = checkIp(context.getBuyerIp());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getCardNumber() != null) {
            HitDetail hit = checkCardNumber(context.getCardNumber());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getCardToken() != null) {
            HitDetail hit = checkCardToken(context.getCardToken());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getBuyerEmail() != null) {
            HitDetail hit = checkEmail(context.getBuyerEmail());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getBuyerPhone() != null) {
            HitDetail hit = checkPhone(context.getBuyerPhone());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getBuyerId() != null) {
            HitDetail hit = checkUserId(context.getBuyerId());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        if (context.getDeviceFingerprint() != null && context.getDeviceFingerprint().getDeviceId() != null) {
            HitDetail hit = checkDeviceId(context.getDeviceFingerprint().getDeviceId());
            if (hit != null) {
                hitDetails.add(hit);
            }
        }

        return hitDetails;
    }

    private HitDetail checkIp(String ip) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.IP.name(), ip);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "IP在黑名单中: " + ip);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.IP.name(), ip);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "IP在白名单中: " + ip);
        }
        return null;
    }

    private HitDetail checkCardNumber(String cardNumber) {
        String maskedCard = maskCardNumber(cardNumber);
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.CARD_NUMBER.name(), cardNumber);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "卡号在黑名单中: " + maskedCard);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.CARD_NUMBER.name(), cardNumber);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "卡号在白名单中: " + maskedCard);
        }
        return null;
    }

    private HitDetail checkCardToken(String cardToken) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.CARD_TOKEN.name(), cardToken);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "卡令牌在黑名单中: " + cardToken);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.CARD_TOKEN.name(), cardToken);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "卡令牌在白名单中: " + cardToken);
        }
        return null;
    }

    private HitDetail checkEmail(String email) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.EMAIL.name(), email);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "邮箱在黑名单中: " + email);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.EMAIL.name(), email);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "邮箱在白名单中: " + email);
        }
        return null;
    }

    private HitDetail checkPhone(String phone) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.PHONE.name(), phone);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "手机号在黑名单中: " + phone);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.PHONE.name(), phone);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "手机号在白名单中: " + phone);
        }
        return null;
    }

    private HitDetail checkUserId(String userId) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.USER_ID.name(), userId);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "用户ID在黑名单中: " + userId);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.USER_ID.name(), userId);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "用户ID在白名单中: " + userId);
        }
        return null;
    }

    private HitDetail checkDeviceId(String deviceId) {
        ListEntry blacklistEntry = listRepository.getBlacklistEntry(EntryType.DEVICE_ID.name(), deviceId);
        if (blacklistEntry != null) {
            return createHitDetail(blacklistEntry, "设备ID在黑名单中: " + deviceId);
        }

        ListEntry whitelistEntry = listRepository.getWhitelistEntry(EntryType.DEVICE_ID.name(), deviceId);
        if (whitelistEntry != null) {
            return createHitDetail(whitelistEntry, "设备ID在白名单中: " + deviceId);
        }
        return null;
    }

    private HitDetail createHitDetail(ListEntry entry, String description) {
        HitDetail hit = new HitDetail();
        hit.setRuleId("list_rule_" + entry.getListType().name().toLowerCase() + "_" + entry.getEntryType().toLowerCase());
        hit.setRuleName(entry.getListType() == ListType.BLACKLIST ? "黑名单规则" : "白名单规则");
        hit.setRuleType("LIST");
        hit.setScore(entry.getListType() == ListType.BLACKLIST ?
                (entry.getRiskLevel() > 0 ? entry.getRiskLevel() : defaultBlacklistScore) :
                defaultWhitelistScore);
        hit.setDescription(description);
        hit.addHitData("entryType", entry.getEntryType());
        hit.addHitData("value", entry.getValue());
        hit.addHitData("reason", entry.getReason());
        hit.addHitData("source", entry.getSource());
        return hit;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 8) {
            return cardNumber;
        }
        return cardNumber.substring(0, 6) + "******" + cardNumber.substring(cardNumber.length() - 4);
    }

    public int getDefaultBlacklistScore() {
        return defaultBlacklistScore;
    }

    public void setDefaultBlacklistScore(int defaultBlacklistScore) {
        this.defaultBlacklistScore = defaultBlacklistScore;
    }

    public int getDefaultWhitelistScore() {
        return defaultWhitelistScore;
    }

    public void setDefaultWhitelistScore(int defaultWhitelistScore) {
        this.defaultWhitelistScore = defaultWhitelistScore;
    }

    public ListRepository getListRepository() {
        return listRepository;
    }
}
