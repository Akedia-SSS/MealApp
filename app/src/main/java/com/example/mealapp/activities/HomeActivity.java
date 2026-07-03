package com.example.mealapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.mealapp.R;
import com.example.mealapp.adapters.MealAdapter;
import com.example.mealapp.models.Meal;
import com.example.mealapp.network.ApiClient;
import com.example.mealapp.network.ApiConstants;
import com.example.mealapp.utils.DialogUtils;
import com.example.mealapp.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * HomeActivity menampilkan daftar makanan dari TheMealDB API
 * menggunakan RecyclerView + CardView.
 *
 * Alur kerja:
 * 1. onCreate() -> setup Toolbar, RecyclerView, dan Adapter
 * 2. fetchMealList() -> request data ke API via Volley
 * 3. Response JSON di-parsing menjadi List<Meal>
 * 4. List ditampilkan lewat MealAdapter
 * 5. Klik item -> pindah ke DetailActivity membawa idMeal
 */
public class HomeActivity extends AppCompatActivity implements MealAdapter.OnItemClickListener {

    private RecyclerView rvMeals;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private MealAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rvMeals = findViewById(R.id.rvMeals);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        setupRecyclerView();
        fetchMealList();
    }

    /**
     * Menyiapkan RecyclerView dengan LinearLayoutManager (list vertikal)
     * dan menghubungkannya dengan MealAdapter.
     */
    private void setupRecyclerView() {
        adapter = new MealAdapter(this);
        rvMeals.setLayoutManager(new LinearLayoutManager(this));
        rvMeals.setAdapter(adapter);
    }

    /**
     * Mengambil daftar makanan dari API menggunakan Volley JsonObjectRequest.
     */
    private void fetchMealList() {
        // Cek koneksi internet terlebih dahulu
        if (!NetworkUtils.isInternetAvailable(this)) {
            showEmptyOrError(false);
            DialogUtils.showErrorDialog(this, getString(R.string.error_network));
            return;
        }

        showLoading(true);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                ApiConstants.URL_LIST_MEAL,
                null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        showLoading(false);
                        List<Meal> meals = parseMealResponse(response);
                        if (meals.isEmpty()) {
                            showEmptyOrError(true);
                        } else {
                            adapter.setMealList(meals);
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        showLoading(false);
                        showEmptyOrError(false);
                        DialogUtils.showErrorDialog(HomeActivity.this,
                                getString(R.string.error_network));
                    }
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(request);
    }

    /**
     * Mem-parsing JSONObject response API menjadi List<Meal>.
     * Struktur response TheMealDB: { "meals": [ {...}, {...} ] }
     * Jika tidak ada hasil, field "meals" akan bernilai null (JSONObject.NULL).
     */
    private List<Meal> parseMealResponse(JSONObject response) {
        List<Meal> meals = new ArrayList<>();
        try {
            if (response.isNull("meals")) {
                return meals; // list kosong -> data tidak ditemukan
            }
            JSONArray mealsArray = response.getJSONArray("meals");
            for (int i = 0; i < mealsArray.length(); i++) {
                JSONObject obj = mealsArray.getJSONObject(i);
                meals.add(Meal.fromJson(obj));
            }
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.error_network), Toast.LENGTH_SHORT).show();
        }
        return meals;
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? android.view.View.VISIBLE : android.view.View.GONE);
        if (isLoading) {
            tvEmpty.setVisibility(android.view.View.GONE);
        }
    }

    private void showEmptyOrError(boolean showEmptyText) {
        tvEmpty.setVisibility(showEmptyText ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    /**
     * Dipanggil ketika salah satu item makanan di-klik.
     * Membuka DetailActivity dan mengirim idMeal lewat Intent extra.
     */
    @Override
    public void onItemClick(Meal meal) {
        Intent intent = new Intent(HomeActivity.this, DetailActivity.class);
        intent.putExtra("idMeal", meal.getIdMeal());
        startActivity(intent);
    }

    // ===== Menu Toolbar (icon search) =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            startActivity(new Intent(HomeActivity.this, SearchActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
