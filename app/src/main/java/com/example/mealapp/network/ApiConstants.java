package com.example.mealapp.network;

/**
 * Menyimpan semua konstanta URL endpoint TheMealDB API.
 * Memisahkan URL di satu tempat memudahkan maintenance
 * jika suatu saat base URL berubah.
 */
public class ApiConstants {

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    // Endpoint untuk mengambil semua/daftar makanan (list awal Home Screen)
    public static final String URL_LIST_MEAL = BASE_URL + "search.php?s=";

    // Endpoint pencarian berdasarkan keyword, keyword akan ditambahkan di belakang
    public static final String URL_SEARCH_MEAL = BASE_URL + "search.php?s=";

    // Endpoint detail makanan berdasarkan idMeal, id akan ditambahkan di belakang
    public static final String URL_DETAIL_MEAL = BASE_URL + "lookup.php?i=";
}
