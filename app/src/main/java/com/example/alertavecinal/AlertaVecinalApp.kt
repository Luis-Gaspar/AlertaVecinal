package com.example.alertavecinal

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class AlertaVecinalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val osmConfig = Configuration.getInstance()
        osmConfig.load(this, getSharedPreferences("osmdroid", MODE_PRIVATE))
        osmConfig.userAgentValue = "AlertaVecinal/1.0 (contact: admin@alertavecinal.edu.mx)"
        osmConfig.osmdroidTileCache?.deleteRecursively()
    }
}
