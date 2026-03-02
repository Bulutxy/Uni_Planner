
// Odev DAO
package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.myapplication.data.entity.Odev;
import java.util.List;

@Dao
public interface OdevDao {

    @Insert
    void odevEkle(Odev odev);

    @Delete
    void odevSil(Odev odev);

    @Query("SELECT * FROM odevler WHERE userId = :userId ORDER BY tarih ASC")
    List<Odev> tumOdevleriGetirByUser(int userId);

    @Query("DELETE FROM odevler WHERE userId = :userId AND strftime('%s', tarih) < strftime('%s', 'now')")
    void gecmisOdevleriSilByUser(int userId);


}


