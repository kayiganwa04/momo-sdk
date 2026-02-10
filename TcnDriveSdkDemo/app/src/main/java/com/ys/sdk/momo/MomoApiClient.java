package com.ys.sdk.momo;

import android.util.Log;

import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Calls MoMo create payment API (POST /v2/gateway/api/create), builds HMAC-SHA256 signature,
 * returns deeplink or payUrl for the app to open.
 */
public class MomoApiClient {

    private static final String TAG = "MomoApiClient";

    private final MomoConfig config;
    private final MomoApi api;

    public MomoApiClient(MomoConfig config) {
        this.config = config;
        OkHttpClient client = new OkHttpClient.Builder().build();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(config.getBaseUrl() + "/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        this.api = retrofit.create(MomoApi.class);
    }

    /**
     * Create payment and return deeplink/payUrl via callback.
     *
     * @param amount   amount in VND
     * @param orderId  your order id (unique)
     * @param orderInfo short description for user
     */
    public void createPayment(long amount, String orderId, String orderInfo, MomoPaymentCallback callback) {
        String requestId = orderId + "_" + System.currentTimeMillis();
        String extraData = "";
        String rawSignature = "accessKey=" + config.getAccessKey()
                + "&amount=" + amount
                + "&extraData=" + extraData
                + "&ipnUrl=" + config.getIpnUrl()
                + "&orderId=" + orderId
                + "&orderInfo=" + orderInfo
                + "&partnerCode=" + config.getPartnerCode()
                + "&redirectUrl=" + config.getRedirectUrl()
                + "&requestId=" + requestId
                + "&requestType=captureWallet";

        String signature = hmacSha256(rawSignature, config.getSecretKey());
        if (signature == null) {
            callback.onError("Failed to compute signature");
            return;
        }

        MomoCreateRequest req = new MomoCreateRequest();
        req.partnerCode = config.getPartnerCode();
        req.accessKey = config.getAccessKey();
        req.requestId = requestId;
        req.amount = amount;
        req.orderId = orderId;
        req.orderInfo = orderInfo != null ? orderInfo : "Pay coffee";
        req.redirectUrl = config.getRedirectUrl();
        req.ipnUrl = config.getIpnUrl();
        req.requestType = "captureWallet";
        req.signature = signature;
        req.lang = "vi";
        req.extraData = extraData;

        api.create(req).enqueue(new Callback<MomoCreateResponse>() {
            @Override
            public void onResponse(Call<MomoCreateResponse> call, Response<MomoCreateResponse> response) {
                if (!response.isSuccessful()) {
                    callback.onError("HTTP " + response.code());
                    return;
                }
                MomoCreateResponse body = response.body();
                if (body == null) {
                    callback.onError("Empty response");
                    return;
                }
                if (body.resultCode != 0) {
                    callback.onError(body.message != null ? body.message : "resultCode=" + body.resultCode);
                    return;
                }
                String deeplink = body.deeplink;
                String payUrl = body.payUrl;
                if (deeplink != null && !deeplink.isEmpty()) {
                    callback.onPaymentCreated(deeplink, payUrl != null ? payUrl : deeplink);
                } else if (payUrl != null && !payUrl.isEmpty()) {
                    callback.onPaymentCreated(payUrl, payUrl);
                } else {
                    callback.onError("No deeplink or payUrl in response");
                }
            }

            @Override
            public void onFailure(Call<MomoCreateResponse> call, Throwable t) {
                Log.e(TAG, "create payment failed", t);
                callback.onError(t.getMessage() != null ? t.getMessage() : "Network error");
            }
        });
    }

    private static String hmacSha256(String data, String secretKey) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secretKey.getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] hash = mac.doFinal(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            Log.e(TAG, "hmacSha256 error", e);
            return null;
        }
    }
}
