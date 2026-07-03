package com.example.mealapp.network;

import android.content.Context;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * ApiClient adalah Singleton untuk mengelola RequestQueue Volley.
 *
 * Kenapa pakai Singleton?
 * Karena RequestQueue sebaiknya hanya dibuat SATU KALI selama aplikasi
 * berjalan (bukan setiap kali request), supaya lebih efisien dan
 * tidak membuang-buang resource.
 */
public class ApiClient {

    private static ApiClient instance;
    private RequestQueue requestQueue;
    private static Context ctx;

    private ApiClient(Context context) {
        ctx = context;
        requestQueue = getRequestQueue();
    }

    /**
     * Mengambil instance ApiClient (dibuat hanya sekali/lazy initialization).
     */
    public static synchronized ApiClient getInstance(Context context) {
        if (instance == null) {
            instance = new ApiClient(context.getApplicationContext());
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            // getApplicationContext() dipakai supaya tidak terjadi memory leak
            requestQueue = Volley.newRequestQueue(ctx.getApplicationContext());
        }
        return requestQueue;
    }

    /**
     * Method bantuan untuk menambahkan request langsung ke queue.
     */
    public <T> void addToRequestQueue(Request<T> req) {
        getRequestQueue().add(req);
    }
}
