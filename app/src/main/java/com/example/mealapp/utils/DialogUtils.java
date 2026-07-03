package com.example.mealapp.utils;

import android.app.AlertDialog;
import android.content.Context;

import com.example.mealapp.R;

/**
 * Class bantuan untuk menampilkan AlertDialog error secara seragam
 * di seluruh aplikasi (Home, Search, Detail), supaya tidak menulis
 * ulang kode AlertDialog di setiap Activity.
 */
public class DialogUtils {

    public static void showErrorDialog(Context context, String message) {
        new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.error_title))
                .setMessage(message)
                .setPositiveButton(context.getString(R.string.ok), null)
                .setCancelable(true)
                .show();
    }
}
