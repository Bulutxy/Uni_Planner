package com.example.myapplication.data.entity;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "odevler")
public class Odev {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int userId;
    public String ad;
    public String ders;
    public String tarih;
    public long bildirimZamani;

    @Ignore
    public Odev(int userId, String ad, String ders, String tarih, long bildirimZamani) {
        this.userId = userId;
        this.ad = ad;
        this.ders = ders;
        this.tarih = tarih;
        this.bildirimZamani = bildirimZamani;
    }

    public Odev() {

    }
}