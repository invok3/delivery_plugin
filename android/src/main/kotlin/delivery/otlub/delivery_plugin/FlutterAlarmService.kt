package delivery.otlub.delivery_plugin


import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat //to notify
import androidx.core.app.PendingIntentCompat
import androidx.core.app.NotificationCompat.Action

class FlutterAlarmService : Service() {

    private var entryPoint: String = "flutterAlarmScreen"
    private lateinit var firebaseMessage: Any
    private val channelId = "delivery_alarm_service"
    private val channelName = "Delivery Alarm Service"
    private val title = "Delivery Alarm"
    private val message = "New Orders To be Checked"
    private val notificationID = 1;

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stopService") {
            stopForeground(true)
            stopSelf()
            return START_NOT_STICKY
        }else{
            val entrypointOverride = intent?.getStringExtra("entryPoint")
            val firebaseMessageOverride = intent?.getStringExtra("message")
            if (entrypointOverride != null) {
                entryPoint = entrypointOverride
            }
            if (firebaseMessageOverride != null) {
                firebaseMessage = firebaseMessageOverride
            }
            startForeground(notificationID, createNotification())
        }
        return START_NOT_STICKY
    }

    private fun createNotification(): Notification {
        Log.d("FlutterAlarmService.kt", "createNotification")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_HIGH).apply {
                description = channelName
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(this,FlutterAlarmActivity::class.java)
        contentIntent.putExtra("entryPoint",entryPoint)
        val pendingIntent = PendingIntentCompat.getActivity(this,0,contentIntent,PendingIntent.FLAG_UPDATE_CURRENT,true)
//        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)

        val cancelIntent = Intent(this, FlutterAlarmService::class.java)
        cancelIntent.action = "stopService"

        val stopPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntentCompat.getForegroundService(this@FlutterAlarmService, 0,cancelIntent,PendingIntent.FLAG_CANCEL_CURRENT,true)
        } else {
            PendingIntentCompat.getService(this@FlutterAlarmService,0,cancelIntent,PendingIntent.FLAG_CANCEL_CURRENT,true)
        }

        val stopServiceAction = Action(android.R.drawable.ic_delete, "Ignore",stopPendingIntent)

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX) // For SDK < 26
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(stopServiceAction)

        return builder.build()
    }

}