package com.findyourpeople.model;

/**
 * Payment info stored with account. Not displayed; used only for secure payment.
 * In production, use a payment processor (e.g. Stripe) and store tokens only.
 */
public class PaymentInfo {
    private final String cardLast4;
    private final String expiryMonth;
    private final String expiryYear;
    private final boolean saved;

    public PaymentInfo(String cardLast4, String expiryMonth, String expiryYear, boolean saved) {
        this.cardLast4 = cardLast4 != null ? cardLast4 : "";
        this.expiryMonth = expiryMonth != null ? expiryMonth : "";
        this.expiryYear = expiryYear != null ? expiryYear : "";
        this.saved = saved;
    }

    public String getCardLast4() { return cardLast4; }
    public String getExpiryMonth() { return expiryMonth; }
    public String getExpiryYear() { return expiryYear; }
    public boolean isSaved() { return saved; }

    public static PaymentInfo empty() {
        return new PaymentInfo("", "", "", false);
    }
}
