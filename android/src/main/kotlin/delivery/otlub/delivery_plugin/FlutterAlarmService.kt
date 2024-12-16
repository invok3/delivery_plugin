package delivery.otlub.delivery_plugin



import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class FlutterAlarmService : Service() {
    private var entryPoint: String? = null

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }
    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        entryPoint = intent?.getStringExtra("entryPoint")
        return START_STICKY
    }

    private fun createNotification(): Notification {
        val channelId = "delivery_alarm_service"
        val channelName = "Delivery Alarm Service"
        val importance = android.app.NotificationManager.IMPORTANCE_HIGH
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                channelName,
                importance
            )
            val notificationManager = getSystemService(android.app.NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        return androidx.core.app.NotificationCompat.Builder(this, channelId)
            .setContentTitle("Delivery Alarm")
            .setContentText("New Orders To be Checked")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            // on click action
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, FlutterAlarmActivity.withEntryPoint(
                entryPoint ?: "flutterAlarmScreen"
            ) ::class.java), PendingIntent.FLAG_MUTABLE))
            .build()
    }

}