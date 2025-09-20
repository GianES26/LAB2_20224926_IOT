package com.example.telecat;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.telecat.databinding.ActivityCatBinding;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class CatActivity extends AppCompatActivity {

    private ActivityCatBinding binding;
    private long startTime;
    private long totalMs;
    private Handler handler = new Handler();
    private Runnable updateRunnable;
    private ArrayList<Bitmap> bitmaps = new ArrayList<>();

    // Code assisted by Grok AI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        int quantity = getIntent().getIntExtra("quantity", 0);
        boolean hasText = getIntent().getBooleanExtra("hasText", false);
        String text = getIntent().getStringExtra("text");

        totalMs = quantity * 4000L;

        if (savedInstanceState != null) {
            startTime = savedInstanceState.getLong("startTime", System.currentTimeMillis());
            totalMs = savedInstanceState.getLong("totalMs", totalMs);
        } else {
            startTime = System.currentTimeMillis();
        }

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadImages(quantity, hasText, text);

        updateRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - startTime;
                long remaining = totalMs - elapsed;
                if (remaining > 0) {
                    binding.timerText.setText((remaining / 1000) + "s");
                    handler.postDelayed(this, 1000);
                } else {
                    binding.timerText.setText("0s");
                    binding.buttonNext.setEnabled(true);
                }
            }
        };
        handler.post(updateRunnable);

        binding.buttonNext.setOnClickListener(v -> {
            Intent intent = new Intent(CatActivity.this, FinishActivity.class);
            intent.putParcelableArrayListExtra("bitmaps", bitmaps);
            startActivity(intent);
        });
    }

    private void loadImages(int quantity, boolean hasText, String text) {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Cargando imágenes...");
        pd.show();

        new Thread(() -> {
            ArrayList<Bitmap> list = new ArrayList<>();
            String baseUrl = "https://cataas.com/cat";
            if (hasText) {
                try {
                    baseUrl += "/says/" + URLEncoder.encode(text, "UTF-8");
                } catch (Exception e) {
                    // Handle
                }
            }

            for (int i = 0; i < quantity; i++) {
                try {
                    URL url = new URL(baseUrl);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        InputStream is = conn.getInputStream();
                        Bitmap bmp = BitmapFactory.decodeStream(is);
                        list.add(bmp);
                        is.close();
                    }
                    conn.disconnect();
                } catch (Exception e) {
                    // Handle error
                }
            }

            bitmaps = list;

            runOnUiThread(() -> {
                pd.dismiss();
                if (list.isEmpty()) {
                    Toast.makeText(CatActivity.this, "Error al cargar imágenes", Toast.LENGTH_SHORT).show();
                } else {
                    CatAdapter adapter = new CatAdapter(list);
                    binding.recyclerView.setAdapter(adapter);
                }
            });
        }).start();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("startTime", startTime);
        outState.putLong("totalMs", totalMs);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateRunnable);
        binding = null;
    }
}