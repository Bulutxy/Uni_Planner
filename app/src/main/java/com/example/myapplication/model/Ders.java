package com.example.myapplication.model;

public class Ders {
    public String ad,basari;
    public int kredi;
    public     double vize, finall;

    public Ders(String ad, int kredi, double vize, double finall) {
        this.ad = ad;
        this.kredi = kredi;
        this.vize = vize;
        this.finall = finall;
    }

    public double ortalama() {
        return vize * 0.4 + finall * 0.6;
    }
    public String basariHesapla()
    {
        if (ortalama()>=50)
        {
            basari="başarılı";
        }
        else
        {
            basari="başarısız";
        }
        return basari;
    }
}
