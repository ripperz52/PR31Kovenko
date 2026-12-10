package com.example.pr31_levenec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class RecordsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        ListView lv = findViewById(R.id.lvRecords);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnClear = findViewById(R.id.btnClear);

        loadRecords(lv);

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(this, StartActivity.class));
            finish();
        });
        btnClear.setOnClickListener(v -> {
            getSharedPreferences("memory_prefs", MODE_PRIVATE)
                    .edit().remove("records").apply();
            loadRecords(lv);
        });
    }

    private void loadRecords(ListView lv) {
        SharedPreferences prefs = getSharedPreferences("memory_prefs", MODE_PRIVATE);
        Set<String> raw = prefs.getStringSet("records", new HashSet<>());
        List<Long> times = new ArrayList<>();
        List<String> dates = new ArrayList<>();
        for (String r : raw) {
            String[] p = r.split("\\|");
            times.add(Long.parseLong(p[0]));
            dates.add(p.length > 1 ? p[1] : "");
        }
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < times.size(); i++) idx.add(i);
        Collections.sort(idx, (a, b) -> Long.compare(times.get(a), times.get(b)));

        List<String> lines = new ArrayList<>();
        int rank = 1;
        for (int i : idx) {
            long ms = times.get(i);
            String t = String.format(Locale.getDefault(),
                    "%02d:%02d", ms / 60000, (ms / 1000) % 60);
            lines.add(rank++ + ".  " + t + "  —  " + dates.get(i));
        }
        if (lines.isEmpty()) lines.add("Пока нет рекордов");

        lv.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, lines));
    }
}