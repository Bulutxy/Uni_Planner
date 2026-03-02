package com.example.myapplication.ui;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.data.database.AppDatabase;
import com.example.myapplication.data.entity.DersProgrami;

import java.util.*;

public class dersProgrami extends AppCompatActivity {

    EditText txtDersAdi, txtDersSuresi, txtBaslangic;
    Spinner spinnerGun;
    Button btnDersEkle;
    ListView listProgram;

    ArrayList<String> programList = new ArrayList<>();
    ArrayAdapter<String> adapter;

    String[] gunler = {"Pazartesi", "Sali", "Carsamba", "Persembe", "Cuma"};
    HashMap<String, ArrayList<String>> haftalikProgram = new HashMap<>();

    int userId;
    AppDatabase db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ders_programi);

        // Kullanıcı ID'si SharedPreferences'ten alınıyor (login sonrası)
        userId = getSharedPreferences("UniPlannerUser", MODE_PRIVATE).getInt("userId", -1);
        if (userId == -1) {
            Toast.makeText(this, "Kullanıcı bilgisi yok!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        db = AppDatabase.getInstance(this);

        txtDersAdi = findViewById(R.id.txtDersAdi);
        txtDersSuresi = findViewById(R.id.txtDersSuresi);
        txtBaslangic = findViewById(R.id.txtBaslangic);
        spinnerGun = findViewById(R.id.spinnerGun);
        btnDersEkle = findViewById(R.id.btnDersEkle);
        listProgram = findViewById(R.id.listProgram);

        // Spinner ayarlama
        ArrayAdapter<String> gunAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, gunler);
        spinnerGun.setAdapter(gunAdapter);

        // Haftalık program için boş listeler
        for (String gun : gunler) {
            haftalikProgram.put(gun, new ArrayList<>());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, programList);
        listProgram.setAdapter(adapter);

        guncelleListe();

        btnDersEkle.setOnClickListener(v -> dersEkle());


        listProgram.setOnItemLongClickListener((parent, view, position, id) -> {

            new AlertDialog.Builder(dersProgrami.this)
                    .setTitle("Programı Sil")
                    .setMessage("Tüm ders programı silinsin mi?")
                    .setPositiveButton("Evet", (dialog, which) -> {

                        // DAO metodu burada kullanılıyor
                        db.dersProgramiDao().deleteUserDersler(userId);

                        // Listeyi yenile
                        guncelleListe();

                        Toast.makeText(this, "Ders programı silindi", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hayır", null)
                    .show();

            return true;
        });

    }

    private void dersEkle() {
        String dersAdi = txtDersAdi.getText().toString();
        String sureStr = txtDersSuresi.getText().toString();
        String baslangic = txtBaslangic.getText().toString();
        String gun = spinnerGun.getSelectedItem().toString();

        if (dersAdi.isEmpty() || sureStr.isEmpty() || baslangic.isEmpty()) {
            Toast.makeText(this, "Tum alanlari doldur", Toast.LENGTH_SHORT).show();
            return;
        }

        int dersSayisi = Integer.parseInt(sureStr);
        int saat = Integer.parseInt(baslangic.split(":")[0]);
        int dakika = Integer.parseInt(baslangic.split(":")[1]);

        ArrayList<String> gunListesi = haftalikProgram.get(gun);

        for (int i = 0; i < dersSayisi; i++) {
            String bas = formatSaat(saat, dakika);

            // 50 dk ders
            dakika += 50;
            if (dakika >= 60) {
                saat++;
                dakika -= 60;
            }

            String bit = formatSaat(saat, dakika);
            String satir = dersAdi + "  " + bas + " - " + bit;
            gunListesi.add(satir);

            // DB kaydı
            DersProgrami ders = new DersProgrami();
            ders.setUserId(userId);
            ders.setDersAdi(dersAdi);
            ders.setGun(gun);
            ders.setBaslangic(bas);
            ders.setBitis(bit);
            db.dersProgramiDao().insert(ders);

            // 10 dk mola
            dakika += 10;
            if (dakika >= 60) {
                saat++;
                dakika -= 60;
            }
        }

        guncelleListe();
        txtDersAdi.setText("");
        txtDersSuresi.setText("");
        txtBaslangic.setText("");
    }


    private void guncelleListe() {
        programList.clear();

        // DB'den kullanıcıya özel dersleri al
        List<DersProgrami> dersler = db.dersProgramiDao().getDerslerByUser(userId);

        for (String gun : gunler) {
            programList.add("- " + gun + " -");

            boolean dersVar = false;
            for (DersProgrami d : dersler) {
                if (d.getGun().equals(gun)) {
                    programList.add("   " + d.getDersAdi() + "  " + d.getBaslangic() + " - " + d.getBitis());
                    dersVar = true;
                }
            }

            if (!dersVar) {
                programList.add("   Ders yok");
            }
        }

        adapter.notifyDataSetChanged();
    }

    private String formatSaat(int s, int d) {
        return String.format(Locale.getDefault(), "%02d:%02d", s, d);
    }
}
