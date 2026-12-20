package com.example.data.local

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PersistableBundle
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {
    private const val CHANNEL_ID = "nawashef_reminders"
    const val EXTRA_NAVIGATE_ROUTE = "navigate_to_route"
    private const val WATER_JOB_ID = 4101
    private const val MEAL_JOB_ID = 4102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nawashef Wellness Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Hydration, meal logging, and community updates"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        targetRoute: String = "home"
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_ROUTE, targetRoute)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    fun syncScheduledReminders(
        context: Context,
        notificationsEnabled: Boolean,
        waterRemindersEnabled: Boolean,
        mealRemindersEnabled: Boolean,
        isArabic: Boolean
    ) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as? JobScheduler ?: return
        val component = ComponentName(context, NawashefReminderJobService::class.java)

        if (!notificationsEnabled || !waterRemindersEnabled) {
            scheduler.cancel(WATER_JOB_ID)
        } else {
            val extras = PersistableBundle().apply {
                putString("kind", "WATER")
                putBoolean("isArabic", isArabic)
            }
            val waterJob = JobInfo.Builder(WATER_JOB_ID, component)
                .setPeriodic(2 * 60 * 60 * 1000L) // every 2 hours
                .setPersisted(true)
                .setExtras(extras)
                .build()
            scheduler.schedule(waterJob)
        }

        if (!notificationsEnabled || !mealRemindersEnabled) {
            scheduler.cancel(MEAL_JOB_ID)
        } else {
            val extras = PersistableBundle().apply {
                putString("kind", "MEAL")
                putBoolean("isArabic", isArabic)
            }
            val mealJob = JobInfo.Builder(MEAL_JOB_ID, component)
                .setPeriodic(5 * 60 * 60 * 1000L) // every 5 hours
                .setPersisted(true)
                .setExtras(extras)
                .build()
            scheduler.schedule(mealJob)
        }
    }
}

class NawashefReminderJobService : JobService() {
    override fun onStartJob(params: JobParameters?): Boolean {
        val kind = params?.extras?.getString("kind") ?: "WATER"
        val isArabic = params?.extras?.getBoolean("isArabic", true) ?: true

        if (kind == "MEAL") {
            val title = if (isArabic) "تذكير تسجيل وجبتك" else "Meal Logging Reminder"
            val body = if (isArabic) {
                "لا تنسَ تسجيل وجبتك أو مسحها لمتابعة سعراتك بدقة."
            } else {
                "Log or scan your meal to stay aligned with your daily goal."
            }
            NotificationHelper.showReminderNotification(
                context = applicationContext,
                notificationId = 2002,
                title = title,
                body = body,
                targetRoute = "home"
            )
        } else {
            val title = if (isArabic) "وقت شرب الماء" else "Time to Hydrate"
            val body = if (isArabic) {
                "اشرب كوب ماء الآن للحفاظ على نشاطك وترطيب جسمك."
            } else {
                "Drink a glass of water to hit today's hydration target."
            }
            NotificationHelper.showReminderNotification(
                context = applicationContext,
                notificationId = 2001,
                title = title,
                body = body,
                targetRoute = "home"
            )
        }

        jobFinished(params, false)
        return false
    }

    override fun onStopJob(params: JobParameters?): Boolean = false
}
