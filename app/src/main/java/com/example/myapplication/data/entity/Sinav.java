package com.example.myapplication.data.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "sinavlar")
public class Sinav {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;       // Hangi kullanıcıya ait
    public String dersAdi;
    public String tarih;     // yyyy-MM-dd
    public String saat;      // HH:mm
    public long bildirimZamani;

    // Tüm alanları alacak constructor

    @Ignore
    public Sinav(int userId, String dersAdi, String tarih, String saat, long bildirimZamani) {
        this.userId = userId;
        this.dersAdi = dersAdi;
        this.tarih = tarih;
        this.saat = saat;
        this.bildirimZamani = bildirimZamani;
    }

    // Room için boş constructor
    public Sinav() {}
}
