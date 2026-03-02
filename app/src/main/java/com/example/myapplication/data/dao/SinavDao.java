package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.myapplication.data.entity.Sinav;

import java.util.List;

@Dao
public interface SinavDao {

    @Insert
    void sinavEkle(Sinav s);

    @Delete
    void sinavSil(Sinav s);

    @Query("SELECT * FROM sinavlar WHERE userId = :userId ORDER BY tarih ASC, saat ASC")
    List<Sinav> getSinavlarByUser(int userId);

    @Query("DELETE FROM sinavlar WHERE userId = :userId AND bildirimZamani < :now")
    void gecmisSinavlariSilByUser(int userId,long now);



}
