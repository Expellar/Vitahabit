package com.example.sleeptrackermealplan

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

object NotificationHelper {

    private const val CHANNEL_ID = "achievement_channel"
    private const val CHANNEL_NAME = "Achievements"
    private const val CHANNEL_DESC = "Notifikasi untuk achievement yang dicapai"

    // Fungsi ini wajib dipanggil sekali (misal di Application class atau Activity utama)
    // untuk mendaftarkan channel notifikasi.
    fun createNotificationChannel(context: Context) {
        // Hanya buat channel di Android 8.0 (API 26) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC
            }

            // Daftarkan channel ke sistem
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Fungsi untuk mengirim notifikasi
    fun sendAchievementNotification(
        context: Context,
        title: String,
        description: String
    ) {
        // 1. Buat notifikasinya
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_achievement_moon) // Ganti dengan ikon notifikasi Anda
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true) // Menutup notifikasi saat diklik

        // 2. Tampilkan notifikasi
        // (Pastikan Anda sudah meminta izin POST_NOTIFICATIONS di Android 13+)
        with(NotificationManagerCompat.from(context)) {
            // notificationId harus unik untuk setiap notifikasi
            // Di sini kita gunakan ID sederhana
            val notificationId = System.currentTimeMillis().toInt()
            notify(notificationId, builder.build())
        }
    }
}