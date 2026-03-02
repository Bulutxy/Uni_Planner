package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.myapplication.data.entity.DersProgrami;

import java.util.List;

@Dao
public interface DersProgramiDao {

    @Insert
    void insert(DersProgrami ders);

    @Query("SELECT * FROM ders_programi WHERE userId = :userId")
    List<DersProgrami> getDerslerByUser(int userId);

    @Query("DELETE FROM ders_programi WHERE userId = :userId")
    void deleteUserDersler(int userId);
}
