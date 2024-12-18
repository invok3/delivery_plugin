package delivery.otlub.delivery_plugin

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.Action
import androidx.core.app.PendingIntentCompat
import androidx.core.app.ServiceCompat


class FlutterAlarmService : Service() {

    private var entryPoint: String? = null
    private var firebaseMessage: String? = null
    private val channelId = "delivery_alarm_service"
    private val channelName = "Delivery Alarm Service"
    private val title = "Delivery Alarm"
    private val message = "New Orders To be Checked"
    private val notificationID = 1945
    private var mediaPlayer: MediaPlayer? = null
    private val defaultRingtoneReference: Uri = Settings.System.DEFAULT_RINGTONE_URI
    private var actualRingtoneUri: Uri? = null
//    private val silentUri:Uri =  Uri.parse("android.resource://" + this.packageName + "/" + R.raw.silent); // Silent audio file if needed

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        actualRingtoneUri =
            RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)
        Log.d("TAG", "Default Ringtone Reference: $defaultRingtoneReference")
        Log.d("TAG", "Actual Ringtone URI: $actualRingtoneUri")
        if (intent?.action == "stopService") {
            stopRingtone()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                stopForeground(true)
            }
            stopSelf()
        } else {
            // Wake the device
            wakeDevice()

            // Show the incoming call screen
            showIncomingCallScreen()

            val entrypointOverride = intent?.getStringExtra("entryPoint")
            val firebaseMessageOverride = intent?.getStringExtra("message")
            if (entrypointOverride != null) {
                entryPoint = entrypointOverride
            }
            if (firebaseMessageOverride != null) {
                firebaseMessage = firebaseMessageOverride
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Log.d("FlutterAlarmService", "starting new")
                ServiceCompat.startForeground(
                    this, notificationID, createNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
                )
            } else {
                Log.d("FlutterAlarmService", "starting old")
                ServiceCompat.startForeground(
                    this, notificationID, createNotification(),
                    512
                )
            }
            Log.d(this.javaClass.name, "Trying to acquireWakeLock")
            startRingtone()
        }
        return START_NOT_STICKY
    }

    private fun createNotification(): Notification {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelName
                setSound(
                    Uri.EMPTY, AudioAttributes.Builder()
                        .build()
                )
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(this, FlutterAlarmActivity::class.java)
        contentIntent.putExtra("entryPoint", entryPoint)
        val pendingIntent = PendingIntentCompat.getActivity(
            this,
            0,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT,
            true
        )
//        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)


        val cancelIntent = Intent(this, FlutterAlarmService::class.java)
        cancelIntent.action = "stopService"

        val stopPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntentCompat.getForegroundService(
                this@FlutterAlarmService,
                0,
                cancelIntent,
                PendingIntent.FLAG_CANCEL_CURRENT,
                true
            )
        } else {
            PendingIntentCompat.getService(
                this@FlutterAlarmService,
                0,
                cancelIntent,
                PendingIntent.FLAG_CANCEL_CURRENT,
                true
            )
        }

        val stopServiceAction = Action(android.R.drawable.ic_delete, "Ignore", stopPendingIntent)

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)// Replace with your call icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_MAX) // Heads-up lower if not working For SDK < 26
            .setCategory(NotificationCompat.CATEGORY_ALARM) // call or alarm
            .setDefaults(NotificationCompat.DEFAULT_ALL) // defaults all hover for details
            //.setSilent(true) // hides notification alongside with sound
            //set sound to default ringtone
            .setSound(null)
            .setAutoCancel(true) // ??
            .setContentIntent(pendingIntent) // when clicked
            .addAction(stopServiceAction) // actions
            .setFullScreenIntent(pendingIntent, true) // if locked
        // more details...
        return builder.build()
    }

    private fun wakeDevice() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP or PowerManager.ON_AFTER_RELEASE,
            "MyApp::MyWakelockTag"
        )
        wakeLock.acquire(3000) // Wake the device for 3 seconds
    }

    private fun showIncomingCallScreen() {
        val intent = Intent(this, FlutterAlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun startRingtone() {
        // Initialize MediaPlayer
        mediaPlayer = MediaPlayer.create(this, actualRingtoneUri)
        mediaPlayer!!.isLooping = true
        mediaPlayer!!.start()
    }

    // Stop the alarm when needed
    private fun stopRingtone() {
        mediaPlayer!!.stop()
        mediaPlayer!!.release()
        mediaPlayer = null
    }

}