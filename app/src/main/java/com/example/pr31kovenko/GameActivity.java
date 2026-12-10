package com.example.pr31_levenec;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.GridView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class GameActivity extends AppCompatActivity {

    /** Сколько миллисекунд вторая открытая карточка видна, прежде чем её закроют/удалят */
    private static final long REVEAL_DELAY_MS = 700;

    private GridView mGrid;
    private GridAdapter mAdapter;
    private TextView tvTimer;
    private long startTime;
    private boolean gameActive;
    private boolean isChecking;                // защита от третьего клика во время паузы

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (!gameActive) return;
            tvTimer.setText("Время: " + format(System.currentTimeMillis() - startTime));
            handler.postDelayed(this, 500);
        }
    };

    /** Выполняется через REVEAL_DELAY_MS после второй карточки */
    private final Runnable checkRunnable = () -> {
        mAdapter.checkOpenCells();   // совпали → удалить; разные → закрыть
        isChecking = false;
        if (mAdapter.checkGameOver()) finishGame();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        mGrid      = findViewById(R.id.field);
        tvTimer    = findViewById(R.id.tvTimer);
        Button btnRestart = findViewById(R.id.btnRestart);
        Button btnMenu    = findViewById(R.id.btnMenu);

        startNewGame();

        mGrid.setOnItemClickListener((parent, view, position, id) -> {
            // игнорируем клик, пока игра не активна или уже идёт проверка пары
            if (!gameActive || isChecking) return;
            if (!mAdapter.openCell(position)) return;

            // если это вторая открытая карточка — запускаем отложенную проверку
            if (mAdapter.getOpenCount() == 2) {
                isChecking = true;
                handler.postDelayed(checkRunnable, REVEAL_DELAY_MS);
            }
        });

        btnRestart.setOnClickListener(v -> startNewGame());
        btnMenu.setOnClickListener(v -> {
            handler.removeCallbacks(checkRunnable);
            startActivity(new Intent(this, StartActivity.class));
            finish();
        });
    }

    private void startNewGame() {
        handler.removeCallbacks(checkRunnable);   // сброс возможной отложенной проверки
        isChecking = false;

        SharedPreferences prefs = getSharedPreferences("memory_prefs", MODE_PRIVATE);
        String set     = prefs.getString("picture_set", "animal");
        int    bgColor = prefs.getInt("bg_color", Color.BLACK);

        mAdapter = new GridAdapter(this, 6, 6, set, bgColor);
        mGrid.setNumColumns(6);
        mGrid.setBackgroundColor(bgColor);
        mGrid.setAdapter(mAdapter);

        startTime = System.currentTimeMillis();
        gameActive = true;
        tvTimer.setText("Время: 00:00");
        handler.removeCallbacks(timerRunnable);
        handler.post(timerRunnable);
    }

    private void finishGame() {
        gameActive = false;
        handler.removeCallbacks(timerRunnable);
        long elapsed = System.currentTimeMillis() - startTime;
        saveRecord(elapsed);

        new AlertDialog.Builder(this)
                .setTitle("Победа!")
                .setMessage("Время: " + format(elapsed))
                .setPositiveButton("Ещё раз", (d, w) -> startNewGame())
                .setNeutralButton("Рекорды", (d, w) -> {
                    startActivity(new Intent(this, RecordsActivity.class));
                    finish();
                })
                .setNegativeButton("В меню", (d, w) -> {
                    startActivity(new Intent(this, StartActivity.class));
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void saveRecord(long elapsedMs) {
        SharedPreferences prefs = getSharedPreferences("memory_prefs", MODE_PRIVATE);
        Set<String> set = new HashSet<>(prefs.getStringSet("records", new HashSet<>()));

        String date = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                .format(new Date());
        set.add(elapsedMs + "|" + date);

        List<String> list = new ArrayList<>(set);
        list.sort((a, b) -> Long.compare(
                Long.parseLong(a.split("\\|")[0]),
                Long.parseLong(b.split("\\|")[0])));

        Set<String> top10 = new HashSet<>(list.subList(0, Math.min(10, list.size())));
        prefs.edit().putStringSet("records", top10).apply();
    }

    private String format(long ms) {
        long s = ms / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d", s / 60, s % 60);
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameActive = false;
        handler.removeCallbacks(timerRunnable);
        handler.removeCallbacks(checkRunnable);
        isChecking = false;
    }
}