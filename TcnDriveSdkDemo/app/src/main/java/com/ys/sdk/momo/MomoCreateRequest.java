package com.ys.sdk.momo;

import com.google.gson.annotations.SerializedName;

/**
 * MoMo v2 create payment request body.
 * See https://developers.momo.vn/v3/docs/payment/api/wallet/onetime/
 */
public class MomoCreateRequest {

    @SerializedName("partnerCode")
    public String partnerCode;

    @SerializedName("accessKey")
    public String accessKey;

    @SerializedName("requestId")
    public String requestId;

    @SerializedName("amount")
    public long amount;

    @SerializedName("orderId")
    public String orderId;

    @SerializedName("orderInfo")
    public String orderInfo;

    @SerializedName("redirectUrl")
    public String redirectUrl;

    @SerializedName("ipnUrl")
    public String ipnUrl;

    @SerializedName("requestType")
    public String requestType = "captureWallet";

    @SerializedName("signature")
    public String signature;

    @SerializedName("lang")
    public String lang = "vi";

    @SerializedName("extraData")
    public String extraData = "";
}
