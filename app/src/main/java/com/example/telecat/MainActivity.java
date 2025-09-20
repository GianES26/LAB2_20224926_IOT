package com.example.telecat;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.telecat.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private boolean isConnected = false;

    // App developed with assistance from Grok AI for complex parts like API integration, threading, and sensor handling.

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        registerForContextMenu(binding.title); // Extra: Context menu for title color change, for originality.

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Elegir", "Si", "No"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerText.setAdapter(adapter);

        binding.spinnerText.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selected = parent.getItemAtPosition(position).toString();
                binding.editWriteText.setEnabled("Si".equals(selected));
                if (!"Si".equals(selected)) {
                    binding.editWriteText.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        binding.buttonCheckConnection.setOnClickListener(v -> {
            isConnected = checkInternetConnection();
            if (isConnected) {
                Toast.makeText(this, "Success Toast", Toast.LENGTH_SHORT).show();
                binding.buttonStart.setEnabled(true);
                binding.buttonStart.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_green_dark));
            } else {
                Toast.makeText(this, "Error Toast", Toast.LENGTH_SHORT).show();
                binding.buttonStart.setEnabled(false);
                binding.buttonStart.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.darker_gray));
            }
        });

        binding.buttonStart.setOnClickListener(v -> {
            String quantityStr = binding.editQuantity.getText().toString().trim();
            String selected = binding.spinnerText.getSelectedItem().toString();
            String text = binding.editWriteText.getText().toString().trim();

            if (quantityStr.isEmpty() || "Elegir".equals(selected)) {
                Toast.makeText(this, "Complete los campos requeridos", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) throw new Exception();
            } catch (Exception e) {
                Toast.makeText(this, "Cantidad debe ser un número positivo", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean hasText = "Si".equals(selected);
            if (hasText && text.isEmpty()) {
                Toast.makeText(this, "Escriba el texto", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, CatActivity.class);
            intent.putExtra("quantity", quantity);
            intent.putExtra("hasText", hasText);
            intent.putExtra("text", text);
            startActivity(intent);
        });
    }

    private boolean checkInternetConnection() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        Network network = cm.getActiveNetwork();
        if (network != null) {
            NetworkCapabilities caps = cm.getNetworkCapabilities(network);
            return caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
        }
        return false;
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context_color, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.blue) {
            binding.title.setTextColor(ContextCompat.getColor(this, android.R.color.holo_blue_light));
            return true;
        } else if (itemId == R.id.green) {
            binding.title.setTextColor(ContextCompat.getColor(this, android.R.color.holo_green_light));
            return true;
        } else if (itemId == R.id.red) {
            binding.title.setTextColor(ContextCompat.getColor(this, android.R.color.holo_red_light));
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}