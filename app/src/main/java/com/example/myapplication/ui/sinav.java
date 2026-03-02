package com.example.myapplication.ui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.app.AlertDialog;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.entity.Sinav;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class sinav extends AppCompatActivity {

    EditText edtDers, edtTarih, edtSaat;
    Button btnEkle;
    ListView listSinavlar;
    ArrayList<String> sinavListesi;
    ArrayAdapter<String> adapter;
    AppDatabase db;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sinav);

        // Android 13+ bildirim izni
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        edtDers = findViewById(R.id.edtDers);
        edtTarih = findViewById(R.id.edtTarih);
        edtSaat = findViewById(R.id.edtSaat);
        btnEkle = findViewById(R.id.btnEkle);
        listSinavlar = findViewById(R.id.listSinavlar);

        userId = getSharedPreferences("UniPlannerUser", MODE_PRIVATE).getInt("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Kullanıcı bilgisi yok!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        sinavListesi = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sinavListesi);
        listSinavlar.setAdapter(adapter);

        db.sinavDao().gecmisSinavlariSilByUser(userId,System.currentTimeMillis()); // Kullanıcının eski sınavlarını temizle
        sinavlariYukle();

        btnEkle.setOnClickListener(v -> {
            String ders = edtDers.getText().toString().trim();
            String tarih = edtTarih.getText().toString().trim(); // yyyy-MM-dd
            String saat = edtSaat.getText().toString().trim();   // HH:mm

            if (ders.isEmpty() || tarih.isEmpty() || saat.isEmpty()) return;

            long bildirimZamani = 0;
            try {
                String[] tarihParca = tarih.split("-");
                String[] saatParca = saat.split(":");

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.YEAR, Integer.parseInt(tarihParca[0]));
                cal.set(Calendar.MONTH, Integer.parseInt(tarihParca[1]) - 1);
                cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(tarihParca[2]));
                cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(saatParca[0]));
                cal.set(Calendar.MINUTE, Integer.parseInt(saatParca[1]));
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                bildirimZamani = cal.getTimeInMillis();
            } catch (Exception e) {
                e.printStackTrace();
            }

            Sinav s = new Sinav(userId, ders, tarih, saat, bildirimZamani);
            db.sinavDao().sinavEkle(s);

            sinavlariYukle();

            edtDers.setText("");
            edtTarih.setText("");
            edtSaat.setText("");

            kurSinavBildirim(s);
        });

        listSinavlar.setOnItemLongClickListener((parent, view, position, id) -> {
            String secilen = sinavListesi.get(position);
            new AlertDialog.Builder(sinav.this)
                    .setTitle("Sınav Sil")
                    .setMessage("Bu sınav silinsin mi?")
                    .setPositiveButton("Evet", (dialog, which) -> {
                        String[] parca = secilen.split("\\|");
                        String ders = parca[0].trim();
                        String tarih = parca[1].trim();
                        String saat = parca[2].trim();

                        List<Sinav> tumSinavlar = db.sinavDao().getSinavlarByUser(userId);
                        for (Sinav s : tumSinavlar) {
                            if (s.dersAdi.equals(ders) && s.tarih.equals(tarih) && s.saat.equals(saat)) {
                                db.sinavDao().sinavSil(s);
                                break;
                            }
                        }
                        sinavlariYukle();
                    })
                    .setNegativeButton("Hayır", null)
                    .show();
            return true;
        });
    }

    private void sinavlariYukle() {
        sinavListesi.clear();
        List<Sinav> dbSinavlar = db.sinavDao().getSinavlarByUser(userId);
        for (Sinav s : dbSinavlar) {
            sinavListesi.add(s.dersAdi + " | " + s.tarih + " | " + s.saat);
        }
        adapter.notifyDataSetChanged();
    }

    private void kurSinavBildirim(Sinav s) {
        try {
            long[] gecikmeler = { s.bildirimZamani - 24*60*60*1000, s.bildirimZamani - 60*60*1000 }; // 24h ve 1h öncesi

            for (long t : gecikmeler) {
                if (t <= System.currentTimeMillis()) continue;

                Intent intent = new Intent(this, AlarmReceiver.class);
                intent.putExtra("dersAdi", s.dersAdi);
                intent.putExtra("tarih", s.tarih);
                intent.putExtra("saat", s.saat);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                if (alarmManager != null) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pendingIntent);
                    } else {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, t, pendingIntent);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
