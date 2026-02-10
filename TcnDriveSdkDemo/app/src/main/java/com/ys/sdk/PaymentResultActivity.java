package com.ys.sdk;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tcn.drivers.control.TcnDrivesAidlControl;

/**
 * Handles MoMo redirect (tcnapp://payment/result?resultCode=...&orderId=...&amount=...).
 * On success (resultCode == 0) looks up PendingMoMoOrder and calls ship() with shipMethod = "momo".
 */
public class PaymentResultActivity extends AppCompatActivity {

    private static final String TAG = "PaymentResultActivity";

    /** Keyed by orderId; set by MainActivity when creating payment, read here on redirect. */
    public static java.util.Map<String, PendingMoMoOrder> pendingOrders = new java.util.concurrent.ConcurrentHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        Uri data = intent != null ? intent.getData() : null;
        if (data == null) {
            Toast.makeText(this, "No payment result", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String resultCodeStr = data.getQueryParameter("resultCode");
        String orderId = data.getQueryParameter("orderId");
        String amount = data.getQueryParameter("amount");

        int resultCode = -1;
        try {
            if (resultCodeStr != null) resultCode = Integer.parseInt(resultCodeStr);
        } catch (NumberFormatException ignored) { }

        if (resultCode == 0 && orderId != null) {
            PendingMoMoOrder pending = pendingOrders.remove(orderId);
            if (pending != null) {
                String amt = amount != null ? amount : "0";
                TcnDrivesAidlControl.getInstance().ship(
                        pending.slot,
                        pending.cupType,
                        "momo",
                        amt,
                        pending.tradeNo,
                        pending.shipJson
                );
                Toast.makeText(this, "Payment success. Shipping.", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "ship() called: momo, amount=" + amt + ", orderId=" + orderId);
            } else {
                Toast.makeText(this, "Payment success but no pending order for " + orderId, Toast.LENGTH_SHORT).show();
            }
        } else {
            String msg = resultCodeStr != null ? "Payment failed (resultCode=" + resultCode + ")" : "Payment failed";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
