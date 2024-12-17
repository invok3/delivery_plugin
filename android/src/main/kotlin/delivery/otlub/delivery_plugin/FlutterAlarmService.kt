package delivery.otlub.delivery_plugin


import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.Action

class FlutterAlarmService : Service() {
    private var entryPoint: String? = null
    private var message: String? = null
    private val channelId = "delivery_alarm_service"
    private val channelName = "Delivery Alarm Service"
    private val notificationID = 1;

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onCreate() {
        super.onCreate()
        startForeground(notificationID, createNotification())
//        showFullScreenIntent()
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

//    private fun showFullScreenIntent() {
//        val fullScreenIntent = Intent(this, FlutterAlarmActivity.withEntryPoint(entryPoint ?: "flutterAlarmScreen")::class.java).apply {
//            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
//        }
//        val fullScreenPendingIntent = PendingIntent.getActivity(
//            this, 0,
//            fullScreenIntent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//        val notification = createNotification()
//
//        startForeground(notificationID, notification)
//    }

}