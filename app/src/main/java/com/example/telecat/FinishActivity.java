package com.example.telecat;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.telecat.databinding.ActivityFinishBinding;

import java.util.ArrayList;

public class FinishActivity extends AppCompatActivity {

    private ActivityFinishBinding binding;
    public static ArrayList<String> history = new ArrayList<>();

    // App developed with assistance from Grok AI for complex parts like API integration, threading, and sensor handling.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFinishBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        HistoryAdapter adapter = new HistoryAdapter(history);
        binding.recyclerHistory.setAdapter(adapter);

        binding.buttonRestart.setOnClickListener(v -> showRestartDialog());
    }

    private void showRestartDialog() {
        new AlertDialog.Builder(this)
                .setMessage("¿Esta seguro que desea volver a Jugar?")
                .setPositiveButton("Si", (dialog, which) -> {
                    Intent intent = new Intent(FinishActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}