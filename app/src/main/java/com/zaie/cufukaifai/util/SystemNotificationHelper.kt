package com.zaie.cufukaifai.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.zaie.cufukaifai.MainActivity
import com.zaie.cufukaifai.R

/**
 * Helper untuk memaparkan notifikasi pada panel notifikasi peranti (System Tray).
 */
object SystemNotificationHelper {
    private const val CHANNEL_ID = "cufukaifai_notifikasi_sistem"
    private const val CHANNEL_NAME = "Pemberitahuan Sistem"
    private const val CHANNEL_DESC = "Notifikasi untuk pengumuman dan tarikh akhir penting."

    fun showNotification(context: Context, id: String, tajuk: String, kandungan: String) {
        createNotificationChannel(context)

        // Semak kebenaran (Permission) untuk Android 13+
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(tajuk)
            .setContentText(kandungan)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            // Gunakan hash code ID supaya notifikasi yang berbeza tidak bertindih
            notify(id.hashCode(), builder.build())
        }
    }

    private fun createNotificationChannel(context: Context) {
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
            description = CHANNEL_DESC
        }
        val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }
}
