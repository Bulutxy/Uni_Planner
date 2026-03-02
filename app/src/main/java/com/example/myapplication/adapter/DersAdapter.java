package com.example.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.myapplication.R;
import com.example.myapplication.model.Ders;

import java.util.ArrayList;

public class DersAdapter extends ArrayAdapter<Ders> {

    public DersAdapter(Context c, ArrayList<Ders> list) {
        super(c, 0, list);
    }

    @NonNull
    @Override
    public View getView(int pos, View v, @NonNull ViewGroup parent) {
        if (v == null) {
            v = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_ders, parent, false);
        }

        Ders d = getItem(pos);

        TextView ad = v.findViewById(R.id.txtAd);
        TextView detay = v.findViewById(R.id.txtDetay);

        ad.setText(d.ad);
        detay.setText("Kredi: " + d.kredi +
                " | Vize: " + d.vize +
                " | Final: " + d.finall +
                " | Ortalama: " + String.format("%.2f", d.ortalama())+
                " | Başarı: " + d.basariHesapla()
        );
        return v;
    }
}
