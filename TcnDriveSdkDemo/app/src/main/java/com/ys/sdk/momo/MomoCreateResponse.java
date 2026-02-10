package com.ys.sdk.momo;

import com.google.gson.annotations.SerializedName;

/**
 * MoMo v2 create payment response.
 */
public class MomoCreateResponse {

    @SerializedName("partnerCode")
    public String partnerCode;

    @SerializedName("requestId")
    public String requestId;

    @SerializedName("orderId")
    public String orderId;

    @SerializedName("amount")
    public long amount;

    @SerializedName("resultCode")
    public int resultCode;

    @SerializedName("message")
    public String message;

    @SerializedName("payUrl")
    public String payUrl;

    @SerializedName("deeplink")
    public String deeplink;

    @SerializedName("qrCodeUrl")
    public String qrCodeUrl;
}
