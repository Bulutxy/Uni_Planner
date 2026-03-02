package com.example.myapplication.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.myapplication.data.entity.User;

@Dao
public interface UserDao {

    @Insert
    void insert(User user);

    @Query("SELECT * FROM users WHERE email = :email AND sifreHash = :hash LIMIT 1")
    User login(String email, String hash);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getByEmail(String email);
}
