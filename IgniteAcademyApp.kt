package com.ignitescience.academy

import android.app.Application
import com.ignitescience.academy.notifications.AcademyNotificationHelper
import com.ignitescience.academy.notifications.FeeReminderWorker

class IgniteAcademyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AcademyNotificationHelper.createChannels(this)
        FeeReminderWorker.scheduleDailyCheck(this)
    }
}
