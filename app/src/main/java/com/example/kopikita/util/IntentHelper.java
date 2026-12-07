package com.example.kopikita.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.widget.Toast;

import com.example.kopikita.R;

/**
 * Kumpulan IMPLICIT INTENT (Pertemuan 3 - 2.3 Implicit Intents).
 * Kita hanya menyebutkan "aksi" yang diinginkan, Android yang mencarikan aplikasinya.
 */
public final class IntentHelper {

    private static final String TAG = "IntentHelper";

    private IntentHelper() {
    }

    /** Membuka halaman web di browser. */
    public static void openWebsite(Context context, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startSafely(context, intent);
    }

    /** Membuka aplikasi telepon dengan nomor yang sudah terisi. */
    public static void dialPhone(Context context, String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
        startSafely(context, intent);
    }

    /** Membuka aplikasi peta dan mencari alamat. */
    public static void openMap(Context context, String address) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(address)));
        startSafely(context, intent);
    }

    /** Membagikan teks ke aplikasi lain (WhatsApp, Gmail, dll) lewat App Chooser. */
    public static void shareText(Context context, String text) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startSafely(context, Intent.createChooser(intent, context.getString(R.string.share_via)));
    }

    /**
     * Cek dulu apakah ada aplikasi yang bisa menangani intent (resolveActivity)
     * supaya aplikasi tidak crash.
     */
    private static void startSafely(Context context, Intent intent) {
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            Log.w(TAG, "Tidak ada aplikasi untuk intent: " + intent);
            Toast.makeText(context, R.string.no_app_found, Toast.LENGTH_SHORT).show();
        }
    }
}
