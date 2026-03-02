package com.example.myapplication.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.adapter.DersAdapter;
import com.example.myapplication.model.Ders;

import java.util.ArrayList;

public class dersler extends AppCompatActivity implements View.OnClickListener, AdapterView.OnItemClickListener {

    EditText vNot, fNot, adi, krediTxt;
    Button ekle, sil;
    TextView txt1;
    ListView lstv1;

    ArrayList<Ders> dersler;
    DersAdapter adp;
    double ttlnot,ttlkredi,sonuc;

    int silinecek = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dersler);

        vNot = findViewById(R.id.editTextText);
        fNot = findViewById(R.id.editTextText4);
        adi = findViewById(R.id.editTextText3);
        krediTxt = findViewById(R.id.editTextText2);

        ekle = findViewById(R.id.dersEkleBtn);
        sil = findViewById(R.id.button2);
        txt1 = findViewById(R.id.textView);
        lstv1 = findViewById(R.id.listView);


        dersler = new ArrayList<>();
        adp = new DersAdapter(this, dersler);
        lstv1.setAdapter(adp);

        ekle.setOnClickListener(this);
        sil.setOnClickListener(this);
        lstv1.setOnItemClickListener(this);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int i, long id)
    {
        silinecek = i;
        txt1.setText("Seçilen: " + dersler.get(i).ad);
    }


    @Override
    public void onClick(View v) {

        if (v.getId() == R.id.dersEkleBtn)
        {

            if (adi.getText().toString().isEmpty() ||
                    krediTxt.getText().toString().isEmpty() ||
                    vNot.getText().toString().isEmpty() ||
                    fNot.getText().toString().isEmpty()) {
                txt1.setText("Tüm alanları doldur");
                return;
            }

            String ad = adi.getText().toString();
            int kredi = Integer.parseInt(krediTxt.getText().toString());
            double vize = Double.parseDouble(vNot.getText().toString());
            double finall = Double.parseDouble(fNot.getText().toString());


            dersler.add(new Ders(ad, kredi, vize, finall));
            adp.notifyDataSetChanged();


            ttlkredi+=kredi;
            ttlnot+=kredi*(vize*0.4+finall*0.6);

            sonuc=ttlnot/ttlkredi/25;

            if (sonuc>=2)
            {
                String sonucStr = String.valueOf(((int) sonuc));
                txt1.setText(sonucStr+"\ngeçti");
            }
            else
            {
                String sonucStr = String.valueOf(((int) sonuc));
                txt1.setText(sonucStr+"\nkaldı");
            }





            adi.setText(null);
            krediTxt.setText(null);
            vNot.setText(null);
            fNot.setText(null);


        }
        else if (v.getId() == R.id.button2)
        {

            if (silinecek != -1)
            {
                dersler.remove(silinecek);
                adp.notifyDataSetChanged();
                txt1.setText("Ders silindi");
                silinecek = -1;
            }
            else
            {
                txt1.setText("Listeden ders seç");
            }
        }
    }
}
