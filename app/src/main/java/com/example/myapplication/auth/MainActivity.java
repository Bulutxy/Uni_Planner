package com.example.myapplication.auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.entity.User;
import com.example.myapplication.ui.anaMenu;

import java.security.MessageDigest;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    Button btnLogin;
    TextView txtRegister;

    ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);

        btnLogin.setOnClickListener(v -> giris());
        txtRegister.setOnClickListener(v ->
                startActivity(new Intent(this, kayitOl.class)));
    }

    private void giris() {
        String email = edtUsername.getText().toString().trim().toLowerCase();
        String sifre = edtPassword.getText().toString();
        String sifreHash = hash(sifre);

        executor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            User u = db.userDao().login(email, sifreHash);

            if (u == null) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Hatalı giriş", Toast.LENGTH_SHORT).show());
                return;
            }

            SharedPreferences sp = getSharedPreferences("UniPlannerUser", MODE_PRIVATE);
            sp.edit().putInt("userId", u.id).apply();

            runOnUiThread(() -> {
                startActivity(new Intent(this, anaMenu.class));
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
