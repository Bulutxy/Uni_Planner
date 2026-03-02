package com.example.myapplication.data.entity;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "ders_programi")
public class DersProgrami {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int userId;       // Hangi kullanıcıya ait
    private String dersAdi;
    private String gun;
    private String baslangic;
    private String bitis;

    public DersProgrami() { }


    @Ignore
    public DersProgrami(int userId, String dersAdi, String gun, String baslangic, String bitis) {
        this.userId = userId;
        this.dersAdi = dersAdi;
        this.gun = gun;
        this.baslangic = baslangic;
        this.bitis = bitis;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDersAdi() { return dersAdi; }
    public void setDersAdi(String dersAdi) { this.dersAdi = dersAdi; }

    public String getGun() { return gun; }
    public void setGun(String gun) { this.gun = gun; }

    public String getBaslangic() { return baslangic; }
    public void setBaslangic(String baslangic) { this.baslangic = baslangic; }

    public String getBitis() { return bitis; }
    public void setBitis(String bitis) { this.bitis = bitis; }
}
