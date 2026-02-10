package com.ys.sdk.momo;

/**
 * Callback for MoMo create-payment result (deeplink / payUrl or error).
 */
public interface MomoPaymentCallback {

    /**
     * Payment was created; open the deeplink (or payUrl) to let user pay in MoMo app.
     */
    void onPaymentCreated(String deeplink, String payUrl);

    /**
     * Create payment failed (network or API error).
     */
    void onError(String message);
}
