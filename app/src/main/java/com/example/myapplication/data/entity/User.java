package com.example.myapplication.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String ad;
    public String email;
    public String sifreHash;

    public User(String ad, String email, String sifreHash) {
        this.ad = ad;
        this.email = email;
        this.sifreHash = sifreHash;
    }
}
