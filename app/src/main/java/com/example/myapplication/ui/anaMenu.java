package com.example.myapplication.ui;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapplication.R;
import com.example.myapplication.auth.MainActivity;

public class anaMenu extends AppCompatActivity implements View.OnClickListener {

    CardView cardDersler, cardProgram, cardSinav, cardOdev;
    Button btnCİK;
    int currentUserId; // Kullanıcı ID'sini burada tutalım

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ana_menu);

        // 1. ADIM: Giriş bilgisini oku
        SharedPreferences pref = getSharedPreferences("GirisBilgisi", MODE_PRIVATE);
        currentUserId = pref.getInt("user_id", -1);

        // 2. ADIM: Eğer giriş yapılmamışsa kapıdan geri çevir
        if (currentUserId == -1) {
            Toast.makeText(this, "Kullanıcı bilgisi yok, lütfen giriş yapın.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        // Görünümleri bağla
        cardDersler = findViewById(R.id.cardDersler);
        cardProgram = findViewById(R.id.cardProgram);
        cardSinav   = findViewById(R.id.cardSinav);
        cardOdev    = findViewById(R.id.cardOdev);
        btnCİK      = findViewById(R.id.btnCikis);

        // Tıklama dinleyicileri
        cardDersler.setOnClickListener(this);
        cardProgram.setOnClickListener(this);
        cardSinav.setOnClickListener(this);
        cardOdev.setOnClickListener(this);
        btnCİK.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        // 3. ADIM: Sayfalara giderken USER_ID'yi de beraberinde gönder!
        if (id == R.id.cardDersler) {
            Intent intent = new Intent(this, dersler.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
        else if (id == R.id.cardProgram) {
            Intent intent = new Intent(this, dersProgrami.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
        else if (id == R.id.cardSinav) {
            Intent intent = new Intent(this, sinav.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
        else if (id == R.id.cardOdev) {
            Intent intent = new Intent(this, odevler.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        }
        else if (id == R.id.btnCikis) {
            // 4. ADIM: Çıkış yaparken hafızayı temizle
            SharedPreferences pref = getSharedPreferences("GirisBilgisi", MODE_PRIVATE);
            pref.edit().clear().apply();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }
}