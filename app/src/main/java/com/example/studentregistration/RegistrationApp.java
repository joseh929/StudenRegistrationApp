package com.example.studentregistration;

import android.app.Application;
import com.google.firebase.database.FirebaseDatabase;

public class RegistrationApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Enables local SQLite disk caching for offline support
        FirebaseDatabase.getInstance().setPersistenceEnabled(true);
    }
}
