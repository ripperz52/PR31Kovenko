package com.example.pr31_levenec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    private static final String[] BG_NAMES = {
            "Чёрный", "Белый"
    };
    private static final int[] BG_COLORS = {
            Color.BLACK, Color.WHITE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Spinner spBg = findViewById(R.id.spBg);
        RadioButton rbAnimals = findViewById(R.id.rbAnimals);
        RadioButton rbPeople = findViewById(R.id.rbPeople);

        ArrayAdapter<String> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, BG_NAMES);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spBg.setAdapter(ad);

        SharedPreferences prefs = getSharedPreferences("memory_prefs", MODE_PRIVATE);
        int savedColor = prefs.getInt("bg_color", Color.BLACK);
        for (int i = 0; i < BG_COLORS.length; i++) {
            if (BG_COLORS[i] == savedColor) { spBg.setSelection(i); break; }
        }
        if ("people".equals(prefs.getString("picture_set", "animal"))) {
            rbPeople.setChecked(true);
        } else {
            rbAnimals.setChecked(true);
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            prefs.edit()
                    .putInt("bg_color", BG_COLORS[spBg.getSelectedItemPosition()])
                    .putString("picture_set", rbPeople.isChecked() ? "people" : "animal")
                    .apply();
            backToMenu();
        });
        findViewById(R.id.btnCancel).setOnClickListener(v -> backToMenu());
    }

    private void backToMenu() {
        startActivity(new Intent(this, StartActivity.class));
        finish();
    }
}