package com.iyzipay.riskengine.integration;

import com.iyzipay.model.Address;
import com.iyzipay.model.BasketItem;
import com.iyzipay.model.Buyer;
import com.iyzipay.model.PaymentCard;
import com.iyzipay.request.CreateCheckoutFormInitializeRequest;
import com.iyzipay.request.CreatePaymentRequest;
import com.iyzipay.riskengine.model.DeviceFingerprint;
import com.iyzipay.riskengine.model.RiskContext;

import java.util.List;

public class RiskContextBuilder {

    public static RiskContext fromCheckoutFormRequest(CreateCheckoutFormInitializeRequest request) {
        RiskContext context = new RiskContext();
        context.setConversationId(request.getConversationId());
        context.setAmount(request.getPrice());
        context.setCurrency(request.getCurrency());
        context.setBasketId(request.getBasketId());
        context.setPaymentScene("CHECKOUT_FORM");

        if (request.getBuyer() != null) {
            Buyer buyer = request.getBuyer();
            context.setBuyerId(buyer.getId());
            context.setBuyerEmail(buyer.getEmail());
            context.setBuyerPhone(buyer.getGsmNumber());
            context.setBuyerIp(buyer.getIp());
        }

        if (request.getCardUserKey() != null) {
            context.setCardUserKey(request.getCardUserKey());
        }

        context.addAdditionalData("paymentGroup", request.getPaymentGroup());
        context.addAdditionalData("paymentSource", request.getPaymentSource());
        context.addAdditionalData("callbackUrl", request.getCallbackUrl());
        context.addAdditionalData("forceThreeDS", request.getForceThreeDS());
        context.addAdditionalData("posOrderId", request.getPosOrderId());
        context.addAdditionalData("enabledInstallments", request.getEnabledInstallments());
        context.addAdditionalData("paymentWithNewCardEnabled", request.getPaymentWithNewCardEnabled());
        context.addAdditionalData("debitCardAllowed", request.getDebitCardAllowed());
        context.addAdditionalData("subscriptionPaymentEnabled", request.getSubscriptionPaymentEnabled());
        context.addAdditionalData("payWithIyzico", request.getPayWithIyzico());

        if (request.getBasketItems() != null) {
            context.addAdditionalData("basketItemCount", request.getBasketItems().size());
            context.addAdditionalData("basketItems", buildBasketItemSummary(request.getBasketItems()));
        }

        if (request.getShippingAddress() != null) {
            Address addr = request.getShippingAddress();
            context.addAdditionalData("shippingCity", addr.getCity());
            context.addAdditionalData("shippingCountry", addr.getCountry());
            context.addAdditionalData("shippingZipCode", addr.getZipCode());
        }

        if (request.getBillingAddress() != null) {
            Address addr = request.getBillingAddress();
            context.addAdditionalData("billingCity", addr.getCity());
            context.addAdditionalData("billingCountry", addr.getCountry());
            context.addAdditionalData("billingZipCode", addr.getZipCode());
        }

        return context;
    }

    public static RiskContext fromPaymentRequest(CreatePaymentRequest request) {
        RiskContext context = new RiskContext();
        context.setConversationId(request.getConversationId());
        context.setAmount(request.getPrice());
        context.setCurrency(request.getCurrency());
        context.setBasketId(request.getBasketId());
        context.setPaymentScene("THREEDS_PAYMENT");

        if (request.getBuyer() != null) {
            Buyer buyer = request.getBuyer();
            context.setBuyerId(buyer.getId());
            context.setBuyerEmail(buyer.getEmail());
            context.setBuyerPhone(buyer.getGsmNumber());
            context.setBuyerIp(buyer.getIp());
        }

        if (request.getPaymentCard() != null) {
            PaymentCard card = request.getPaymentCard();
            context.setCardNumber(card.getCardNumber());
            context.setCardToken(card.getCardToken());
            context.setCardUserKey(card.getCardUserKey());
        }

        if (request.getGsmNumber() != null) {
            context.setBuyerPhone(request.getGsmNumber());
        }

        context.addAdditionalData("installment", request.getInstallment());
        context.addAdditionalData("paymentChannel", request.getPaymentChannel());
        context.addAdditionalData("paymentGroup", request.getPaymentGroup());
        context.addAdditionalData("paymentSource", request.getPaymentSource());
        context.addAdditionalData("posOrderId", request.getPosOrderId());
        context.addAdditionalData("connectorName", request.getConnectorName());
        context.addAdditionalData("callbackUrl", request.getCallbackUrl());

        if (request.getBasketItems() != null) {
            context.addAdditionalData("basketItemCount", request.getBasketItems().size());
            context.addAdditionalData("basketItems", buildBasketItemSummary(request.getBasketItems()));
        }

        if (request.getShippingAddress() != null) {
            Address addr = request.getShippingAddress();
            context.addAdditionalData("shippingCity", addr.getCity());
            context.addAdditionalData("shippingCountry", addr.getCountry());
            context.addAdditionalData("shippingZipCode", addr.getZipCode());
        }

        if (request.getBillingAddress() != null) {
            Address addr = request.getBillingAddress();
            context.addAdditionalData("billingCity", addr.getCity());
            context.addAdditionalData("billingCountry", addr.getCountry());
            context.addAdditionalData("billingZipCode", addr.getZipCode());
        }

        return context;
    }

    public static RiskContext withDeviceFingerprint(RiskContext context, DeviceFingerprint fingerprint) {
        if (context != null && fingerprint != null) {
            context.setDeviceFingerprint(fingerprint);
        }
        return context;
    }

    private static String buildBasketItemSummary(List<BasketItem> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (BasketItem item : items) {
            if (sb.length() > 0) {
                sb.append(";");
            }
            sb.append(item.getId()).append(":").append(item.getName()).append(":").append(item.getCategory1());
        }
        return sb.toString();
    }
}
