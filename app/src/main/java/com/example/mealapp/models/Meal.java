package com.example.mealapp.models;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Model Meal merepresentasikan satu data makanan dari TheMealDB API.
 * Class ini bertugas menampung data dan menyediakan method
 * untuk melakukan parsing dari JSONObject hasil response API.
 */
public class Meal {

    private String idMeal;
    private String strMeal;         // Nama makanan
    private String strCategory;     // Kategori makanan
    private String strArea;         // Asal negara/area makanan
    private String strInstructions; // Instruksi/cara memasak
    private String strMealThumb;    // URL gambar makanan
    private String strYoutube;      // URL video YouTube (opsional)

    public Meal() {
        // Constructor kosong
    }

    public Meal(String idMeal, String strMeal, String strCategory, String strArea,
                String strInstructions, String strMealThumb, String strYoutube) {
        this.idMeal = idMeal;
        this.strMeal = strMeal;
        this.strCategory = strCategory;
        this.strArea = strArea;
        this.strInstructions = strInstructions;
        this.strMealThumb = strMealThumb;
        this.strYoutube = strYoutube;
    }

    // ===== Getter & Setter =====

    public String getIdMeal() {
        return idMeal;
    }

    public void setIdMeal(String idMeal) {
        this.idMeal = idMeal;
    }

    public String getStrMeal() {
        return strMeal;
    }

    public void setStrMeal(String strMeal) {
        this.strMeal = strMeal;
    }

    public String getStrCategory() {
        return strCategory;
    }

    public void setStrCategory(String strCategory) {
        this.strCategory = strCategory;
    }

    public String getStrArea() {
        return strArea;
    }

    public void setStrArea(String strArea) {
        this.strArea = strArea;
    }

    public String getStrInstructions() {
        return strInstructions;
    }

    public void setStrInstructions(String strInstructions) {
        this.strInstructions = strInstructions;
    }

    public String getStrMealThumb() {
        return strMealThumb;
    }

    public void setStrMealThumb(String strMealThumb) {
        this.strMealThumb = strMealThumb;
    }

    public String getStrYoutube() {
        return strYoutube;
    }

    public void setStrYoutube(String strYoutube) {
        this.strYoutube = strYoutube;
    }

    /**
     * Method static untuk mengubah satu object JSONObject menjadi object Meal.
     * Digunakan saat parsing response API baik untuk list maupun detail.
     *
     * Menggunakan JSONObject.optString() agar tidak menghasilkan crash/error
     * jika salah satu field tidak ada di dalam response (nilainya null).
     *
     * @param obj JSONObject dari salah satu item response TheMealDB API
     * @return object Meal yang sudah terisi data
     */
    public static Meal fromJson(JSONObject obj) throws JSONException {
        Meal meal = new Meal();
        meal.setIdMeal(obj.optString("idMeal", ""));
        meal.setStrMeal(obj.optString("strMeal", ""));
        meal.setStrCategory(obj.optString("strCategory", "-"));
        meal.setStrArea(obj.optString("strArea", "-"));
        meal.setStrInstructions(obj.optString("strInstructions", "-"));
        meal.setStrMealThumb(obj.optString("strMealThumb", ""));
        meal.setStrYoutube(obj.optString("strYoutube", ""));
        return meal;
    }
}
