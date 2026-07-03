package com.example.mealapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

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

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

/**
 * SearchActivity memungkinkan user mencari makanan berdasarkan keyword
 * yang diketik pada EditText, lalu menampilkan hasilnya di RecyclerView.
 */
public class SearchActivity extends AppCompatActivity implements MealAdapter.OnItemClickListener {

    private EditText etSearch;
    private Button btnSearch;
    private RecyclerView rvSearchResult;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private MealAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // Menampilkan tombol back di toolbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        rvSearchResult = findViewById(R.id.rvSearchResult);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        setupRecyclerView();

        btnSearch.setOnClickListener(v -> performSearch());

        // Memungkinkan pencarian lewat tombol "Search" pada keyboard
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            performSearch();
            return true;
        });
    }

    private void setupRecyclerView() {
        adapter = new MealAdapter(this);
        rvSearchResult.setLayoutManager(new LinearLayoutManager(this));
        rvSearchResult.setAdapter(adapter);
    }

    /**
     * Mengambil keyword dari EditText, lalu memanggil API pencarian.
     */
    private void performSearch() {
        String keyword = etSearch.getText().toString().trim();

        if (TextUtils.isEmpty(keyword)) {
            Toast.makeText(this, R.string.hint_search, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!NetworkUtils.isInternetAvailable(this)) {
            DialogUtils.showErrorDialog(this, getString(R.string.error_network));
            return;
        }

        searchMeal(keyword);
    }

    private void searchMeal(String keyword) {
        showLoading(true);
        tvEmpty.setVisibility(View.GONE);

        // Encode keyword agar aman dikirim sebagai parameter URL (misal ada spasi)
        String encodedKeyword;
        try {
            encodedKeyword = URLEncoder.encode(keyword, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            encodedKeyword = keyword;
        }
        String url = ApiConstants.URL_SEARCH_MEAL + encodedKeyword;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showLoading(false);
                    List<Meal> meals = parseMealResponse(response);
                    if (meals.isEmpty()) {
                        adapter.setMealList(new ArrayList<>());
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        adapter.setMealList(meals);
                    }
                },
                (VolleyError error) -> {
                    showLoading(false);
                    DialogUtils.showErrorDialog(SearchActivity.this,
                            getString(R.string.error_network));
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(request);
    }

    private List<Meal> parseMealResponse(JSONObject response) {
        List<Meal> meals = new ArrayList<>();
        try {
            if (response.isNull("meals")) {
                return meals;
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
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onItemClick(Meal meal) {
        Intent intent = new Intent(SearchActivity.this, DetailActivity.class);
        intent.putExtra("idMeal", meal.getIdMeal());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        // Aksi ketika tombol back pada toolbar ditekan
        onBackPressed();
        return true;
    }
}
