package com.example.myapplication.data.database;

import android.content.Context;
import androidx.room.*;

import com.example.myapplication.data.dao.*;
import com.example.myapplication.data.entity.*;

@Database(
        entities = {Sinav.class, Odev.class, User.class, DersProgrami.class},
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase INSTANCE;

    public abstract SinavDao sinavDao();
    public abstract OdevDao odevDao();
    public abstract UserDao userDao();
    public abstract DersProgramiDao dersProgramiDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "uniplanner_db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return INSTANCE;
    }
}

