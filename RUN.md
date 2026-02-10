# How to Run TcnDriveSdkDemo

## Prerequisites

- **Android Studio** (or command-line Android SDK with `sdkmanager` and `gradlew`)
- **JDK 8+**
- **Android device or emulator** (API 17+)

---

## 1. Open and build the project

```bash
cd "现磨咖啡机&制冰咖啡机-20241101/TcnDriveSdkDemo"
```

- In Android Studio: **File → Open** → select the `TcnDriveSdkDemo` folder.
- Wait for Gradle sync.
- Build: **Build → Make Project** or run:

```bash
./gradlew assembleDebug
```

The APK will be at: `app/build/outputs/apk/debug/app-debug.apk`.

---

## 2. Run on device or emulator

### Option A – Android Studio

1. Connect a device (USB debugging on) or start an emulator.
2. Click **Run** (green play) or **Run → Run 'app'**.
3. Choose the device/emulator.

### Option B – Command line

```bash
./gradlew installDebug
adb shell am start -n com.ys.sdk/.MainActivity
```

---

## 3. Driver APK (for coffee machine control)

To actually control the coffee machine, the **driver APK** must be installed on the same device:

- Package: **`com.tcn.drivers`**
- You should have an APK such as `YsDrive_COFFEE_00_V01.01.20241123.02.apk` in the project root. Install it:

```bash
adb install -r "path/to/YsDrive_COFFEE_00_V01.01.20241123.02.apk"
```

If the driver is not installed, the app still runs but **“Ship only”** and **“Pay with MoMo then 出货”** will not trigger the machine (SDK will not be connected).

---

## 4. MoMo payment (optional)

The app includes **MoMo payment** integration:

1. **Get test credentials** from [MoMo Developers](https://developers.momo.vn/v3/docs/payment/onboarding/test-instructions#e-wallet-test-details) (partner code, access key, secret key).
2. In **`MainActivity.java`**, replace the placeholders in `onCreate()`:

   ```java
   MomoConfig momoConfig = MomoConfig.sandbox(
       "YOUR_PARTNER_CODE",
       "YOUR_ACCESS_KEY",
       "YOUR_SECRET_KEY"
   );
   ```

3. Install the **MoMo (Development)** app on the device from [developers.momo.vn](https://developers.momo.vn) to complete test payments.
4. Flow: tap **“Pay with MoMo then 出货”** → MoMo app opens → pay with test account → redirect back to app → on success, `ship()` is called.

**Do not commit real secret keys.** Use `local.properties` or a backend to provide keys in production.

---

## 5. Summary

| Step | Action |
|------|--------|
| Build | Open `TcnDriveSdkDemo` in Android Studio and build, or `./gradlew assembleDebug` |
| Run app | Run from IDE or `./gradlew installDebug` + `adb shell am start -n com.ys.sdk/.MainActivity` |
| Coffee machine | Install driver APK (`com.tcn.drivers`) on the same device |
| MoMo | Add test credentials in `MainActivity.java` and install MoMo Dev app for testing |

For MoMo integration details, see **MOMO_IMPLEMENTATION.md**.
