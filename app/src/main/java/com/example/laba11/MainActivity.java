package com.example.laba11;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult, tvImageStatus;
    private ProgressBar calcProgress, imageProgress;
    private LinearLayout imageContainer;
    private Button btnCalculate, btnLoadImages;

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvResult = findViewById(R.id.tvResult);
        tvImageStatus = findViewById(R.id.tvImageStatus);
        calcProgress = findViewById(R.id.calcProgress);
        imageProgress = findViewById(R.id.imageProgress);
        imageContainer = findViewById(R.id.imageContainer);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnLoadImages = findViewById(R.id.btnLoadImages);

        btnCalculate.setOnClickListener(v -> startCalculations());
        btnLoadImages.setOnClickListener(v -> startImageLoading());
    }

    private void startCalculations() {
        calcProgress.setVisibility(View.VISIBLE);
        tvResult.setText("Вычисляем...");
        executor.execute(() -> {
            int n = 100;
            int[] array = new int[n];
            Random random = new Random();
            for (int i = 0; i < n; i++) {
                array[i] = random.nextInt(20) - 5;
            }

            try { Thread.sleep(2000); } catch (InterruptedException e) { e.printStackTrace(); }

            long productEvenIndices = 1;
            for (int i = 0; i < n; i += 2) {
                if (array[i] != 0) productEvenIndices *= array[i];
            }
            int firstZero = -1;
            int lastZero = -1;
            for (int i = 0; i < n; i++) {
                if (array[i] == 0) {
                    if (firstZero == -1) firstZero = i;
                    lastZero = i;
                }
            }
            int sumBetween = 0;
            if (firstZero != -1 && lastZero != -1 && firstZero != lastZero) {
                for (int i = firstZero + 1; i < lastZero; i++) {
                    sumBetween += array[i];
                }
            }
            final String resultText = String.format("Произведение (четные индексы): %d\nСумма между нулями: %d", productEvenIndices, sumBetween);

            mainHandler.post(() -> {
                tvResult.setText(resultText);
                calcProgress.setVisibility(View.GONE);
            });
        });
    }

    private void startImageLoading() {
        String[] urls = {
                "https://avatarko.ru/img/kartinka/1/Crazy_Frog.jpg",
                "https://avatarko.ru/img/kartinka/33/luna_muzyka_gitara_kosmonavt_32547.jpg",
                "https://avatarko.ru/img/kartinka/31/devushka_siluet_luna_30785.jpg",
                "https://avatarko.ru/img/kartinka/31/siluet_volk_luna_30155.jpg"
        };
        imageContainer.removeAllViews();
        imageProgress.setVisibility(View.VISIBLE);
        imageProgress.setMax(urls.length);
        imageProgress.setProgress(0);

        executor.execute(() -> {
            for (int i = 0; i < urls.length; i++) {
                Bitmap bitmap = downloadBitmap(urls[i]);
                int finalI = i + 1;
                mainHandler.post(() -> {
                    if (bitmap != null) {
                        ImageView iv = new ImageView(MainActivity.this);
                        iv.setPadding(0, 8, 0, 8);
                        iv.setImageBitmap(bitmap);
                        imageContainer.addView(iv);
                    }
                    imageProgress.setProgress(finalI);
                    tvImageStatus.setText("Загружено: " + finalI + " из " + urls.length);

                    if (finalI == urls.length) {
                        imageProgress.setVisibility(View.GONE);
                    }
                });
                try { Thread.sleep(500); } catch (InterruptedException e) { e.printStackTrace(); }
            }
        });
    }

    private Bitmap downloadBitmap(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}