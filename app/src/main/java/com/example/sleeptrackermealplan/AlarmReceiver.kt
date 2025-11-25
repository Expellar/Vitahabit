package com.example.sleeptrackermealplan

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        createNotificationChannel(context)

        val title = intent.getStringExtra("EXTRA_TITLE") ?: "Alarm"
        val message = intent.getStringExtra("EXTRA_MESSAGE") ?: "Time to wake up!"
        val notificationId = intent.getIntExtra("EXTRA_ID", 123)

        // 1. CHECK SETTINGS BEFORE SHOWING
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val isMealAlarm = notificationId >= 200 // We used IDs 200+ for meals

        // Check Master Switches (Notification Settings)
        val showNotification = if (isMealAlarm) {
            prefs.getBoolean("notif_meal", true)
        } else {
            prefs.getBoolean("notif_bedtime", true)
        }

        if (!showNotification) {
            return // Stop here if user turned off notifications
        }

        // Check Sound Modes (Sound & Haptics)
        val soundMode = if (isMealAlarm) {
            prefs.getInt("sound_meal_mode", 0) // 0=Both, 1=Sound, 2=Off
        } else {
            prefs.getInt("sound_sleep_mode", 0)
        }

        // 2. Build Notification based on Sound Mode
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, tapIntent, PendingIntent.FLAG_IMMUTABLE)

        val builder = NotificationCompat.Builder(context, "ALARM_CHANNEL_ID")
            .setSmallIcon(R.drawable.icon_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Apply Sound Logic
        if (soundMode != 2) { // If NOT 'Off'
            builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
        } else {
            builder.setSound(null)
        }

        // Apply Vibration Logic
        if (soundMode == 0) { // If 'Sound & Vibrate'
            builder.setVibrate(longArrayOf(0, 500, 200, 500)) // Vibration pattern
        } else {
            builder.setVibrate(null) // No vibration
        }

        // 3. Show
        val notificationManager = NotificationManagerCompat.from(context)
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify(notificationId, builder.build())
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Alarm Channel"
            val descriptionText = "Channel for Alarms"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("ALARM_CHANNEL_ID", name, importance).apply {
                description = descriptionText
                enableVibration(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}