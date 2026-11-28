package com.ignitescience.academy.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ignitescience.academy.R
import com.ignitescience.academy.data.local.AcademyDatabase
import kotlinx.coroutines.flow.first
import java.time.YearMonth
import java.util.concurrent.TimeUnit

object AcademyNotificationHelper {
    const val CHANNEL_FEE = "fee_reminders_channel"
    const val CHANNEL_EXAM = "exam_updates_channel"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_FEE,
                    "Fee Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Monthly academy fee due notifications" }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_EXAM,
                    "Exam Updates",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Examination schedules and published results" }
            )
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        NotificationManagerCompat.from(context).notify(notificationId, builder.build())
    }
}

class FeeReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val dao = AcademyDatabase.getInstance(applicationContext).academyDao()
        val monthKey = YearMonth.now().toString()
        val allStudents = dao.observeAllStudents().first()
        val paidStudentIds = dao.getPaidFeesForMonth(monthKey).map { it.studentId }.toSet()
        val unpaidCount = allStudents.count { it.id !in paidStudentIds }

        if (unpaidCount > 0) {
            AcademyNotificationHelper.showNotification(
                context = applicationContext,
                channelId = AcademyNotificationHelper.CHANNEL_FEE,
                notificationId = 1001,
                title = applicationContext.getString(R.string.fee_reminder_title),
                body = "$unpaidCount student(s) have pending monthly fees for $monthKey."
            )
        }
        return Result.success()
    }

    companion object {
        fun scheduleDailyCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<FeeReminderWorker>(24, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "ignite_daily_fee_check",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
