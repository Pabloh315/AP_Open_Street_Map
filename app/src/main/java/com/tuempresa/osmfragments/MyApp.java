package com.tuempresa.osmfragments;


import android.app.Application;

import org.osmdroid.config.Configuration;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Configuration.getInstance().setUserAgentValue(getPackageName());
    }
}

