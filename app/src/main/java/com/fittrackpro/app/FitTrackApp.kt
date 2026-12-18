package com.fittrackpro.app

import android.app.Application
import com.fittrackpro.app.data.db.AppDatabase

class FitTrackApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppDatabase.getInstance(this)
    }
}
