package com.galaxypulse.app

import android.app.Application
import com.galaxypulse.app.worker.FotaCheckWorker
import com.galaxypulse.app.worker.NotificationHelper

class GalaxyPulseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        FotaCheckWorker.schedule(this)
    }
}
