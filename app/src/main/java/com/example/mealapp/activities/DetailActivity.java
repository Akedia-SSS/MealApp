package com.example.mealapp.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.bumptech.glide.Glide;
import com.example.mealapp.R;
import com.example.mealapp.models.Meal;
import com.example.mealapp.network.ApiClient;
import com.example.mealapp.network.ApiConstants;
import com.example.mealapp.utils.DialogUtils;
import com.example.mealapp.utils.NetworkUtils;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * DetailActivity menampilkan detail lengkap satu makanan:
 * gambar besar, nama, kategori, area, instruksi memasak,
 * dan tombol untuk membuka video YouTube (jika tersedia).
 *
 * Activity ini menerima idMeal lewat Intent extra dari
 * HomeActivity maupun SearchActivity.
 */
public class DetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID_MEAL = "idMeal";

    private ScrollView scrollDetail;
    private ProgressBar progressBar;
    private ImageView imgDetailThumb;
    private TextView tvDetailName, tvDetailCategory, tvDetailArea, tvDetailInstructions;
    private Button btnWatchVideo;

    private String youtubeUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();

        String idMeal = getIntent().getStringExtra(EXTRA_ID_MEAL);
        if (TextUtils.isEmpty(idMeal)) {
            Toast.makeText(this, R.string.error_network, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fetchMealDetail(idMeal);
    }

    private void bindViews() {
        scrollDetail = findViewById(R.id.scrollDetail);
        progressBar = findViewById(R.id.progressBar);
        imgDetailThumb = findViewById(R.id.imgDetailThumb);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailArea = findViewById(R.id.tvDetailArea);
        tvDetailInstructions = findViewById(R.id.tvDetailInstructions);
        btnWatchVideo = findViewById(R.id.btnWatchVideo);
    }

    /**
     * Mengambil detail makanan dari API berdasarkan idMeal.
     */
    private void fetchMealDetail(String idMeal) {
        if (!NetworkUtils.isInternetAvailable(this)) {
            showLoading(false);
            DialogUtils.showErrorDialog(this, getString(R.string.error_network));
            return;
        }

        showLoading(true);

        String url = ApiConstants.URL_DETAIL_MEAL + idMeal;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,
                response -> {
                    showLoading(false);
                    Meal meal = parseMealDetail(response);
                    if (meal != null) {
                        displayMeal(meal);
                    } else {
                        DialogUtils.showErrorDialog(this, getString(R.string.data_not_found));
                    }
                },
                error -> {
                    showLoading(false);
                    DialogUtils.showErrorDialog(DetailActivity.this,
                            getString(R.string.error_network));
                }
        );

        ApiClient.getInstance(this).addToRequestQueue(request);
    }

    /**
     * Response detail TheMealDB berbentuk { "meals": [ {...satu object...} ] }
     */
    private Meal parseMealDetail(JSONObject response) {
        try {
            if (response.isNull("meals")) {
                return null;
            }
            JSONArray mealsArray = response.getJSONArray("meals");
            if (mealsArray.length() == 0) {
                return null;
            }
            return Meal.fromJson(mealsArray.getJSONObject(0));
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Menampilkan data Meal ke seluruh view di layar.
     */
    private void displayMeal(Meal meal) {
        scrollDetail.setVisibility(View.VISIBLE);

        // Judul toolbar mengikuti nama makanan
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(meal.getStrMeal());
        }

        tvDetailName.setText(meal.getStrMeal());
        tvDetailCategory.setText(meal.getStrCategory());
        tvDetailArea.setText(meal.getStrArea());
        tvDetailInstructions.setText(meal.getStrInstructions());

        Glide.with(this)
                .load(meal.getStrMealThumb())
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .centerCrop()
                .into(imgDetailThumb);

        youtubeUrl = meal.getStrYoutube();

        if (!TextUtils.isEmpty(youtubeUrl)) {
            btnWatchVideo.setVisibility(View.VISIBLE);
            btnWatchVideo.setOnClickListener(v -> openYoutubeVideo());
        } else {
            // Jika video tidak tersedia, tombol disembunyikan
            btnWatchVideo.setVisibility(View.GONE);
        }
    }

    /**
     * Membuka link YouTube menggunakan Intent ACTION_VIEW,
     * yang otomatis mengarahkan ke aplikasi YouTube atau browser.
     */
    private void openYoutubeVideo() {
        if (TextUtils.isEmpty(youtubeUrl)) {
            Toast.makeText(this, R.string.video_not_available, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl));
        startActivity(intent);
    }

    private void showLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (isLoading) {
            scrollDetail.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
