package com.ys.sdk.momo;

/**
 * MoMo API configuration (sandbox vs production).
 * Use test credentials from https://developers.momo.vn for local dev.
 * Do NOT commit secretKey; use local.properties or BuildConfig for production.
 */
public class MomoConfig {

    /** Sandbox: https://test-payment.momo.vn */
    public static final String BASE_URL_SANDBOX = "https://test-payment.momo.vn";
    /** Production */
    public static final String BASE_URL_PRODUCTION = "https://payment.momo.vn";

    private final String baseUrl;
    private final String partnerCode;
    private final String accessKey;
    private final String secretKey;
    private final String redirectUrl;
    private final String ipnUrl;

    public MomoConfig(boolean useSandbox,
                      String partnerCode,
                      String accessKey,
                      String secretKey,
                      String redirectUrl,
                      String ipnUrl) {
        this.baseUrl = useSandbox ? BASE_URL_SANDBOX : BASE_URL_PRODUCTION;
        this.partnerCode = partnerCode;
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.redirectUrl = redirectUrl != null ? redirectUrl : "tcnapp://payment/result";
        this.ipnUrl = ipnUrl != null ? ipnUrl : "";
    }

    public String getBaseUrl() { return baseUrl; }
    public String getPartnerCode() { return partnerCode; }
    public String getAccessKey() { return accessKey; }
    public String getSecretKey() { return secretKey; }
    public String getRedirectUrl() { return redirectUrl; }
    public String getIpnUrl() { return ipnUrl; }

    /** Create sandbox config. Replace with your test credentials from MoMo Developers. */
    public static MomoConfig sandbox(String partnerCode, String accessKey, String secretKey) {
        return new MomoConfig(true, partnerCode, accessKey, secretKey,
                "tcnapp://payment/result", "");
    }
}
