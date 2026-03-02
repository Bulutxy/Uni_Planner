package com.example.myapplication.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.entity.User;

import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class kayitOl extends AppCompatActivity implements View.OnClickListener {

    EditText edtAd, edtEmail, edtSifre, edtSifreTekrar;
    Button btnKayit;
    TextView txtGiris;

    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kayit_ol);

        edtAd = findViewById(R.id.edtAd);
        edtEmail = findViewById(R.id.edtEmail);
        edtSifre = findViewById(R.id.edtSifre);
        edtSifreTekrar = findViewById(R.id.edtSifreTekrar);
        btnKayit = findViewById(R.id.btnKayit);
        txtGiris = findViewById(R.id.txtGiris);

        btnKayit.setOnClickListener(this);
        txtGiris.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnKayit) kayitOlustur();
        else finish();
    }

    private void kayitOlustur() {
        String ad = edtAd.getText().toString().trim();
        String email = edtEmail.getText().toString().trim().toLowerCase();
        String sifre = edtSifre.getText().toString();
        String tekrar = edtSifreTekrar.getText().toString();

        if (ad.isEmpty() || email.isEmpty() || sifre.isEmpty() || !sifre.equals(tekrar)) {
            Toast.makeText(this, "Bilgiler hatalı", Toast.LENGTH_SHORT).show();
            return;
        }

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);

            if (db.userDao().getByEmail(email) != null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Email zaten kayıtlı", Toast.LENGTH_SHORT).show());
                return;
            }

            db.userDao().insert(new User(ad, email, hash(sifre)));

            runOnUiThread(() -> {
                Toast.makeText(this, "Kayıt başarılı", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    private String hash(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
