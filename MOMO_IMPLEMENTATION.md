# MoMo Payment API Integration Guide

This guide covers which files to change and how to develop and test MoMo payments locally in TcnDriveSdkDemo.

---

## 1. Files You Will Touch

| File | Purpose |
|------|--------|
| **`app/build.gradle`** | Add dependencies: Retrofit/OkHttp (or Volley) for calling MoMo API, and optional Gson (you already have it). |
| **`app/src/main/AndroidManifest.xml`** | Add `INTERNET` permission; add intent-filter for **redirect URL** so MoMo can open your app after payment. |
| **`app/src/main/java/com/ys/sdk/MainActivity.java`** | Trigger MoMo payment before/after user taps “出货”; pass `shipMethod = "momo"` and `amount` into `ship()` when payment succeeds. |
| **New: `app/src/main/java/com/ys/sdk/momo/MomoApiClient.java`** | Call MoMo **create payment** API (POST `/v2/gateway/api/create`), build signature, and return `deeplink` / `payUrl`. |
| **New: `app/src/main/java/com/ys/sdk/momo/MomoConfig.java`** | Hold partner code, access key, secret key, and base URL (sandbox vs production). Use BuildConfig or local-only config for keys. |
| **New: `app/src/main/java/com/ys/sdk/momo/MomoPaymentCallback.java`** | Interface or handler for success/failure so `MainActivity` can call `ship()` on success. |
| **`app/src/main/res/values/strings.xml`** | Optional: store non-secret values (e.g. partner code label). **Do not** put secret key in strings or in code. |
| **`app/src/main/res/layout/activity_main.xml`** | Optional: add a “Pay with MoMo” button or reuse “出货” to mean “Pay with MoMo then ship”. |

### Flow in code

- User taps “出货” (or “Pay with MoMo”) → **MainActivity** calls **MomoApiClient** to create payment.
- **MomoApiClient** builds request, signs with HMAC-SHA256, calls MoMo `create` API, returns `deeplink` (or `payUrl`).
- **MainActivity** opens the `deeplink` (Intent with browser or MoMo app).
- After payment, MoMo redirects to your **redirectUrl** (with query params: `resultCode`, `orderId`, `amount`, etc.).
- Your app is opened via the intent-filter for that URL; **MainActivity** (or a dedicated Result Activity) reads params, verifies signature if needed, then:
  - On success: call `ship()` with `shipMethod = "momo"` and `amount = &lt;paid amount&gt;`.
  - On failure: show error, do not ship.

---

## 2. Dependencies (`app/build.gradle`)

Add network and (optional) crypto for signature:

```gradle
android {
    // ... existing config
}

dependencies {
    // Existing
    implementation fileTree(dir: "libs", include: ["*.jar"])
    implementation 'androidx.appcompat:appcompat:1.2.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.0.2'
    api "com.google.code.gson:gson:$gsonVersion"

    // MoMo / network
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.9.3'
}
```

You can use OkHttp only (no Retrofit) if you prefer a single POST.

---

## 3. AndroidManifest.xml

- Add **INTERNET** permission (required for API calls).
- Register a **redirect handler**: either an activity that handles your redirect URL (e.g. `https://yourdomain.com/payment/result` or a custom scheme like `tcnapp://payment/result`). MoMo will open this URL after payment; your app should catch it and read query params.

Example (custom scheme; replace with your real host/path if using App Links):

```xml
<manifest ...>
    <uses-permission android:name="android.permission.INTERNET" />

    <application ...>
        <activity android:name=".MainActivity" ...>
            ...
        </activity>
        <!-- Optional: dedicated activity for payment return -->
        <activity android:name=".PaymentResultActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="tcnapp" android:host="payment" android:pathPrefix="/result" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

If you use an **https** redirect URL (e.g. `https://yoursite.com/momo/return`), you will need to configure [App Links](https://developer.android.com/training/app-links) and host a small page that can open your app or pass result to it.

---

## 4. MoMo API Details (for `MomoApiClient`)

- **Endpoint (sandbox):** `https://test-payment.momo.vn/v2/gateway/api/create`
- **Method:** POST, JSON body.
- **Important fields:**  
  `partnerCode`, `requestType` = `"captureWallet"`, `requestId`, `amount` (long, VND), `orderId`, `orderInfo`, `redirectUrl`, `ipnUrl`, `lang`, `signature`.
- **Signature:** HMAC-SHA256 over a sorted query string (see [MoMo signature](https://developers.momo.vn/v3/docs/payment/api/other/signature)). Use your **accessKey** and **secretKey** from MoMo partner dashboard.
- **Response:** Use `deeplink` (or `deeplinkMiniApp` if in Mini App context) to open MoMo app; fallback to `payUrl` for web.

Keep **secret key** only in:
- Local `BuildConfig` / `local.properties` (not committed), or
- Your own backend that creates the payment and returns the deeplink to the app (recommended for production).

---

## 5. How to Develop Locally

### 5.1 Use MoMo test environment

- **Base URL:** `https://test-payment.momo.vn`
- **Credentials:** Use test partner code, access key, and secret from [MoMo Developers](https://developers.momo.vn/v3/docs/payment/onboarding/test-instructions#e-wallet-test-details).
- Install **MoMo (Development)** app from [developers.momo.vn](https://developers.momo.vn) on your device/emulator so you can complete test payments.

### 5.2 Redirect URL (bringing user back to your app)

MoMo will redirect the user to your `redirectUrl` after payment. For local dev you have two common options:

1. **Custom scheme (e.g. `tcnapp://payment/result`)**  
   - Set `redirectUrl = "tcnapp://payment/result"` (or similar).  
   - Register an intent-filter for that scheme (see AndroidManifest above).  
   - MoMo may still open this in a browser first; ensure your scheme is handled by your app.

2. **HTTPS URL with a small server**  
   - Run a tiny server locally (e.g. Node/Express, or a simple PHP/Java server).  
   - Expose it with **ngrok**: `ngrok http 3000`.  
   - Set `redirectUrl = "https://your-ngrok-url.ngrok.io/momo/return"`.  
   - That endpoint should respond with a 302 redirect to your app deep link, e.g. `tcnapp://payment/result?orderId=...&resultCode=...&amount=...`, or serve a minimal HTML page that does `window.location = "tcnapp://payment/result?..."`.  
   - Your app’s intent-filter can use an App Link for that HTTPS URL if you host it on a domain you control.

### 5.3 IPN URL (server-to-server notification)

- MoMo will POST payment result to `ipnUrl`. For local dev, this must be a **public** URL (e.g. ngrok).
- Example: `ipnUrl = "https://your-ngrok-url.ngrok.io/momo/ipn"`.
- Your backend should verify the MoMo signature and update order state; the app can rely on redirect for immediate UI and use IPN for reliability.

If you don’t have a backend yet, you can use a placeholder `ipnUrl` for testing (e.g. a request bin or ngrok stub) and rely only on redirect for local development.

### 5.4 Where to put keys (local dev)

- **Option A – App only:**  
  Put partner code / access key / secret in a local config that is **not** committed (e.g. `local.properties` or a `BuildConfig` field from `gradle.properties`).  
  Use test credentials only.

- **Option B – Backend (recommended for production):**  
  Your app calls your backend; the backend calls MoMo create API and returns the deeplink. Secret key stays on the server. For local dev, run the backend locally and point the app to `http://10.0.2.2:PORT` (emulator) or your machine’s LAN IP.

### 5.5 Testing checklist

1. Use test partner code and test MoMo app.
2. Create payment from your app → open deeplink → pay in MoMo (test account).
3. Confirm redirect opens your app and that you read `resultCode`, `orderId`, `amount`.
4. When `resultCode == 0`, call `ship()` with `shipMethod = "momo"` and the paid amount.
5. Optionally verify IPN on your backend (with ngrok) and match with redirect.

---

## 6. Summary

| Topic | Action |
|-------|--------|
| **Files to touch** | `app/build.gradle`, `AndroidManifest.xml`, `MainActivity.java`, optionally `activity_main.xml`, `strings.xml`. |
| **New files** | `MomoApiClient.java`, `MomoConfig.java`, `MomoPaymentCallback.java` (or equivalent); optional `PaymentResultActivity.java` for redirect. |
| **Local env** | MoMo test endpoint + test credentials; MoMo Dev app on device. |
| **Redirect** | Custom scheme (`tcnapp://payment/result`) or HTTPS + ngrok + redirect to app. |
| **Secrets** | Keep in non-committed config or backend; never commit secret key. |

For full API and signature details, use the official docs:  
[One-Time Payments](https://developers.momo.vn/v3/docs/payment/api/wallet/onetime/),  
[Payment SDK (flow)](https://developers.momo.vn/v3/docs/app-center/development-guideline/extras/payment-sdk/).
