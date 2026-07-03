package com.example.mealapp.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;

/**
 * Class bantuan (utility) untuk mengecek status koneksi internet
 * sebelum melakukan request ke API.
 */
public class NetworkUtils {

    /**
     * Mengecek apakah perangkat sedang terhubung ke internet.
     *
     * @param context context aplikasi/activity
     * @return true jika ada koneksi internet aktif, false jika tidak
     */
    public static boolean isInternetAvailable(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        // Cara modern (API 23+) menggunakan NetworkCapabilities
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(cm.getActiveNetwork());
        if (capabilities != null) {
            return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        }

        // Fallback untuk versi lama
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnected();
    }
}
