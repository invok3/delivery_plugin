package delivery.otlub.delivery_plugin


import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat.Action

class FlutterAlarmService : Service() {
    private var entryPoint: String? = null
    private var message: String? = null

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stopService") {
            stopForeground(true)
            stopSelf()
            return START_NOT_STICKY
        }
        
        entryPoint = intent?.getStringExtra("entryPoint")
        message = intent?.getStringExtra("message")
        return START_NOT_STICKY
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
        val stopServiceAction =
            Action(
                android.R.drawable.ic_delete, "Ignore",

                PendingIntent
                    .getService(
                        this, 0, Intent(this, FlutterAlarmService::class.java)
                            .apply {
                                action = "stopService"
                            }, PendingIntent.FLAG_MUTABLE
                    )
            )
        return androidx.core.app.NotificationCompat.Builder(this, channelId)
            .addAction(stopServiceAction)
            .setContentTitle("Delivery Alarm")
            .setContentText("New Orders To be Checked")
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(
                PendingIntent.getActivity(
                    this, 0, Intent(
                        this, FlutterAlarmActivity.withEntryPoint(
                            entryPoint ?: "flutterAlarmScreen"
                        )::class.java
                    ), PendingIntent.FLAG_MUTABLE
                )
            )
            .build()
    }

}