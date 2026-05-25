package com.example.letsmeet;

import android.app.Application;
import android.net.ConnectivityManager;
import android.net.Network;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.yandex.mapkit.MapKitFactory;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        MapKitFactory.setApiKey("0f6b1ecd-1ee3-4b4b-bcfe-1cacfc22c51f");
    }
}