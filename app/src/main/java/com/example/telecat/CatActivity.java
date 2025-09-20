package com.example.telecat;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.telecat.databinding.ActivityCatBinding;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class CatActivity extends AppCompatActivity implements SensorEventListener {

    private ActivityCatBinding binding;
    private CatViewModel viewModel;
    private Handler handler = new Handler();
    private Runnable timerRunnable;
    private Thread imageSwitchThread;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float lastAccel = 0;
    private static final float SHAKE_THRESHOLD = 15f;
    private ProgressDialog progressDialog;

    // App developed with assistance from Grok AI for complex parts like API integration, threading, and sensor handling.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(CatViewModel.class);

        int quantity = getIntent().getIntExtra("quantity", 0);
        boolean hasText = getIntent().getBooleanExtra("hasText", false);
        String text = getIntent().getStringExtra("text");

        binding.quantityText.setText("Cantidad = " + quantity);

        viewModel.totalMs = quantity * 4000L;

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Cargando imágenes...");
        progressDialog.setCancelable(false);

        if (!viewModel.imagesLoaded) {
            viewModel.startTime = System.currentTimeMillis();
            viewModel.currentIndex = 0;
            loadImages(quantity, hasText, text);
        } else {
            updateImageWithAnimation();
            setupTimer();
            startImageSwitchThread();
        }

        binding.buttonNext.setOnClickListener(v -> {
            int interaccionNum = FinishActivity.history.size() + 1;
            FinishActivity.history.add("Interaccion " + interaccionNum + ": " + quantity + " imagenes");
            startActivity(new Intent(CatActivity.this, FinishActivity.class));
        });

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    // Con ayuda de Grok, implementé el consumo de API GET para obtener imágenes de gatos, manejando URL encoding para texto y errores en conexión.
    private void loadImages(int quantity, boolean hasText, String text) {
        progressDialog.show();
        new Thread(() -> {
            ArrayList<Bitmap> list = new ArrayList<>();
            String baseUrl = "https://cataas.com/cat";
            if (hasText) {
                try {
                    baseUrl += "/says/" + URLEncoder.encode(text, "UTF-8");
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Error en texto", Toast.LENGTH_SHORT).show());
                }
            }

            for (int i = 0; i < quantity; i++) {
                Bitmap bmp = null;
                try {
                    URL url = new URL(baseUrl);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                        InputStream is = conn.getInputStream();
                        bmp = BitmapFactory.decodeStream(is);
                        is.close();
                    }
                    conn.disconnect();
                } catch (Exception e) {
                    int finalI = i;
                    runOnUiThread(() -> Toast.makeText(this, "Error cargando imagen " + (finalI +1), Toast.LENGTH_SHORT).show());
                }
                if (bmp != null) {
                    list.add(bmp);
                } else {
                    // If any fails, stop
                    runOnUiThread(() -> {
                        progressDialog.dismiss();
                        Toast.makeText(this, "Fallo al cargar todas las imágenes. Intente de nuevo.", Toast.LENGTH_LONG).show();
                        finish();
                    });
                    return;
                }
            }

            viewModel.bitmaps = list;
            viewModel.imagesLoaded = true;

            runOnUiThread(() -> {
                progressDialog.dismiss();
                if (list.size() == quantity) {
                    updateImageWithAnimation();
                    setupTimer();
                    startImageSwitchThread();
                } else {
                    Toast.makeText(this, "No se cargaron todas las imágenes.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();
    }

    // Usé Grok para configurar el timer persistente usando System.currentTimeMillis para manejar rotaciones y pausas sin detener el conteo.
    private void setupTimer() {
        timerRunnable = new Runnable() {
            @Override
            public void run() {
                long elapsed = System.currentTimeMillis() - viewModel.startTime;
                long remaining = viewModel.totalMs - elapsed;
                if (remaining > 0) {
                    long min = remaining / 60000;
                    long sec = (remaining % 60000) / 1000;
                    binding.timerText.setText(String.format("Tiempo restante %02d:%02d", min, sec));
                    handler.postDelayed(this, 1000);
                } else {
                    binding.timerText.setText("Tiempo restante 00:00");
                    binding.buttonNext.setEnabled(true);
                    if (imageSwitchThread != null) imageSwitchThread.interrupt();
                }
            }
        };
        handler.post(timerRunnable);
    }

    // Grok me ayudó a implementar el hilo para cambiar imágenes cada 4s sin bloquear UI, usando runOnUiThread y animaciones.
    private void startImageSwitchThread() {
        imageSwitchThread = new Thread(() -> {
            while (viewModel.currentIndex < viewModel.bitmaps.size() - 1) {
                try {
                    Thread.sleep(4000);
                    runOnUiThread(() -> {
                        viewModel.currentIndex++;
                        updateImageWithAnimation();
                    });
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        // Usamos hilo para el cambio de imágenes para evitar bloquear la UI principal, como se requiere en el lab para manejar operaciones timed sin freeze en rotaciones o pausas.
        imageSwitchThread.start();
    }

    private void updateImageWithAnimation() {
        if (viewModel.currentIndex < viewModel.bitmaps.size()) {
            Animation fadeIn = new AlphaAnimation(0, 1);
            fadeIn.setDuration(500);
            binding.catImage.startAnimation(fadeIn);
            binding.catImage.setImageBitmap(viewModel.bitmaps.get(viewModel.currentIndex));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float accel = Math.abs(event.values[0] + event.values[1] + event.values[2] - lastAccel);
        lastAccel = event.values[0] + event.values[1] + event.values[2];
        if (accel > SHAKE_THRESHOLD && viewModel.currentIndex < viewModel.bitmaps.size() - 1) {
            viewModel.currentIndex++;
            updateImageWithAnimation();
            Toast.makeText(this, "¡Shake detectado! Imagen siguiente.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timerRunnable);
        if (imageSwitchThread != null) imageSwitchThread.interrupt();
        if (progressDialog != null && progressDialog.isShowing()) progressDialog.dismiss();
        binding = null;
    }
}