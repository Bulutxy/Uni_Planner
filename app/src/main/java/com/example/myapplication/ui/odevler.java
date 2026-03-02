// Odevler Activity
package com.example.myapplication.ui;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.*;
import android.app.AlertDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.entity.Odev;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class odevler extends AppCompatActivity {

    EditText edtOdevAdi, edtOdevDers, edtOdevTarih;
    Button btnOdevEkle;
    ListView listOdevler;

    ArrayList<String> odevListesi;
    ArrayAdapter<String> adapter;

    AppDatabase db;
    int userId; // Login sonrası SharedPreferences'ten alacağız

    private static final String CHANNEL_ID = "odev_bildirim";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_odevler);

        // Login sonrası userId al
        userId = getSharedPreferences("UniPlannerUser", MODE_PRIVATE).getInt("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Kullanıcı bilgisi yok!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        edtOdevAdi = findViewById(R.id.edtOdevAdi);
        edtOdevDers = findViewById(R.id.edtOdevDers);
        edtOdevTarih = findViewById(R.id.edtOdevTarih);
        btnOdevEkle = findViewById(R.id.btnOdevEkle);
        listOdevler = findViewById(R.id.listOdevler);

        odevListesi = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, odevListesi);
        listOdevler.setAdapter(adapter);

        // Geçmiş ödevleri sil
        db.odevDao().gecmisOdevleriSilByUser(userId);

        // Ödevleri yükle
        odevleriYukle();

        createNotificationChannel();

        btnOdevEkle.setOnClickListener(v -> {
            String ad = edtOdevAdi.getText().toString().trim();
            String ders = edtOdevDers.getText().toString().trim();
            String tarih = edtOdevTarih.getText().toString().trim(); // yyyy-MM-dd HH:mm

            if (ad.isEmpty() || ders.isEmpty() || tarih.isEmpty()) return;

            // Tarihten millis hesapla
            long millis = 0;
            try {
                String[] tarihSaat = tarih.split(" ");
                String[] tarihParca = tarihSaat[0].split("-");
                String[] saatParca = tarihSaat[1].split(":");

                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.YEAR, Integer.parseInt(tarihParca[0]));
                cal.set(Calendar.MONTH, Integer.parseInt(tarihParca[1]) - 1);
                cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(tarihParca[2]));
                cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(saatParca[0]));
                cal.set(Calendar.MINUTE, Integer.parseInt(saatParca[1]));
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                millis = cal.getTimeInMillis();
            } catch (Exception e) {
                e.printStackTrace();
            }

            // Ödev nesnesi oluştur (bildirim zamanı dahil)
            Odev o = new Odev(userId, ad, ders, tarih, millis);
            db.odevDao().odevEkle(o);

            odevleriYukle();

            edtOdevAdi.setText("");
            edtOdevDers.setText("");
            edtOdevTarih.setText("");

            // Bildirim kur
            kurBildirim(o);
        });


        listOdevler.setOnItemLongClickListener((parent, view, position, id) -> {
            String secilen = odevListesi.get(position);
            new AlertDialog.Builder(odevler.this)
                    .setTitle("Ödev Sil")
                    .setMessage("Bu ödev silinsin mi?")
                    .setPositiveButton("Evet", (dialog, which) -> {
                        String[] parca = secilen.split("\\|");
                        String ad = parca[0].trim();
                        String ders = parca[1].trim();
                        String tarih = parca[2].trim();

                        List<Odev> tumOdevler = db.odevDao().tumOdevleriGetirByUser(userId);
                        for (Odev o : tumOdevler) {
                            if (o.ad.equals(ad) && o.ders.equals(ders) && o.tarih.equals(tarih)) {
                                db.odevDao().odevSil(o);
                                break;
                            }
                        }
                        odevleriYukle();
                    })
                    .setNegativeButton("Hayır", null)
                    .show();
            return true;
        });
    }

    private void odevleriYukle() {
        odevListesi.clear();
        List<Odev> tumOdevler = db.odevDao().tumOdevleriGetirByUser(userId);
        for (Odev o : tumOdevler) {
            odevListesi.add(o.ad + " | " + o.ders + " | " + o.tarih);
        }
        adapter.notifyDataSetChanged();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Ödev Bildirimleri";
            String description = "Ödevler için hatırlatmalar";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) notificationManager.createNotificationChannel(channel);
        }
    }

    private void kurBildirim(Odev odev) {
        try {
            String[] tarihSaat = odev.tarih.split(" ");
            String[] tarihParca = tarihSaat[0].split("-");
            String[] saatParca = tarihSaat[1].split(":");

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.YEAR, Integer.parseInt(tarihParca[0]));
            cal.set(Calendar.MONTH, Integer.parseInt(tarihParca[1]) - 1);
            cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(tarihParca[2]));
            cal.set(Calendar.HOUR_OF_DAY, Integer.parseInt(saatParca[0]));
            cal.set(Calendar.MINUTE, Integer.parseInt(saatParca[1]));
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            long millis = cal.getTimeInMillis();
            long[] gecikmeler = { millis - 24*60*60*1000, millis - 60*60*1000 };

            for (long t : gecikmeler) {
                if (t <= System.currentTimeMillis()) continue;

                Intent intent = new Intent(this, AlarmReceiver.class);
                intent.putExtra("dersAdi", odev.ad);
                intent.putExtra("ders", odev.ders);
                intent.putExtra("tarih", odev.tarih);

                PendingIntent pendingIntent = PendingIntent.getBroadcast(
                        this,
                        (int) System.currentTimeMillis(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                );

                AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
                if (alarmManager != null) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, pendingIntent);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
