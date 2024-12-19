package delivery.otlub.delivery_plugin

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.PendingIntent.getActivity
import android.app.PendingIntent.getForegroundService
import android.app.PendingIntent.getService
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationCompat.Action


class FlutterAlarmService : Service() {

    private var entryPoint: String? = null
    private var channelId:String? = null
    private var channelName:String? = null
    private var channelDescription:String? = null
    private var title:String? = null
    private var message:String? = null
    private var cancelActionText:String? = null
    private var notificationID:Int = 512
    private var customRingtoneAssetUri: Uri? = null
    private var mediaPlayer: MediaPlayer? = null
    private var actualRingtoneUri: Uri? = null
    private val defaultRingtoneReference: Uri = Settings.System.DEFAULT_RINGTONE_URI

    //    private val silentUri:Uri =  Uri.parse("android.resource://" + this.packageName + "/" + R.raw.silent); // Silent audio file if needed
    private var ringtone: Ringtone? = null


    companion object {
        var isRunning:Boolean = false
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }


    override fun onDestroy() {
        isRunning=false
        super.onDestroy()
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(!getIntentExtras(intent)){
            Log.d(this.javaClass.name,"Unable to start service with non-valid args")
            try {
                killService()
            } catch (e: Exception) {
                Log.d(this.javaClass.name + "onStartCommand => ", "Failed to kill service!")
            }
            return START_NOT_STICKY
        }
        val action = intent?.action
        if (action == "stopService") {
            try {
                killService()
            } catch (e: Exception) {
                Log.d(this.javaClass.name + "onStartCommand => ", "Failed to kill service!")
            }
        } else {
            try {
                runService(intent)
            } catch (e: Exception) {
                Log.d(this.javaClass.name + "onStartCommand => ", "Failed to start service!")
            }
        }
        return START_NOT_STICKY
    }

    private fun getIntentExtras(intent: Intent?):Boolean  {
        if(intent == null) {
            Log.d(this.javaClass.name, "empty args!")
            return false
        }
        entryPoint = intent.getStringExtra("entryPoint")
        if(entryPoint == null){
            Log.d(this.javaClass.name, "No entryPoint: entryPoint is required!")
            return false
        }
        channelId = intent.getStringExtra("channelId")
        if(channelId == null){
            Log.d(this.javaClass.name, "No channelId: channelId is required!")
            return false
        }
        channelName = intent.getStringExtra("channelName")
        if(channelName == null){
            Log.d(this.javaClass.name, "No channelName: channelName is required!")
            return false
        }
        channelDescription = intent.getStringExtra("channelDescription")
        if(channelDescription == null){
            Log.d(this.javaClass.name, "No channelDescription: channelDescription is required!")
            return false
        }
        title = intent.getStringExtra("title")
        if(title == null){
            Log.d(this.javaClass.name, "No title: title is required!")
            return false
        }
        message = intent.getStringExtra("message")
        if(message == null){
            Log.d(this.javaClass.name, "No message: message is required!")
            return false
        }
        notificationID = intent.getIntExtra("notificationID", 512)

        cancelActionText = intent.getStringExtra("cancelActionText")

        val customUri:String? = intent.getStringExtra("customRingtoneAssetUri")
        try {
            customRingtoneAssetUri = Uri.parse(customUri)
        }catch (_:Exception){}

        return true
    }

    private fun createNotification(): Notification {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDescription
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
        val pendingIntent = getActivity(
            this,
            0,
            contentIntent,
            PendingIntent.FLAG_MUTABLE
        )
//        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_MUTABLE)


        val cancelIntent = Intent(this, FlutterAlarmService::class.java)
        cancelIntent.action = "stopService"

        val stopPendingIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getForegroundService(
                this@FlutterAlarmService,
                0,
                cancelIntent,
                PendingIntent.FLAG_MUTABLE
            )
        } else {
            getService(
                this@FlutterAlarmService,
                0,
                cancelIntent,
                PendingIntent.FLAG_MUTABLE
            )
        }



        val builder = NotificationCompat.Builder(this, channelId!!)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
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
            .setFullScreenIntent(pendingIntent, true) // if locked
        if(cancelActionText != null) {
            val stopServiceAction = Action(android.R.drawable.ic_delete, cancelActionText, stopPendingIntent)
            builder.addAction(stopServiceAction) // actions
        }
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
        Log.d(this.javaClass.name, "Trying to start Incoming Call Screen at: $entryPoint")
        val intent = Intent(this, FlutterAlarmActivity::class.java).apply {
            putExtra("entryPoint", entryPoint)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(intent)
    }

    private fun startRingtone() {
        // Initialize MediaPlayer
        val mUri: Uri = actualRingtoneUri ?: defaultRingtoneReference
        Log.d(
            this.javaClass.name, " actualRingtoneUri ${
                if (actualRingtoneUri == null) {
                    "=="
                } else {
                    "!="
                }
            } null"
        )
        Log.d(this.javaClass.name, " Got Ringtone Uri: $mUri")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ringtone = RingtoneManager.getRingtone(this, mUri)
            ringtone!!.isLooping = true
            ringtone!!.play()
        } else {
            mediaPlayer = MediaPlayer.create(this, mUri)
            mediaPlayer!!.isLooping = true
            mediaPlayer!!.start()
        }
    }

    // Stop the alarm when needed
    private fun stopRingtone() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ringtone!!.stop()
            ringtone = null
        } else {
            mediaPlayer!!.stop()
            mediaPlayer!!.release()
            mediaPlayer = null
        }

    }

    private fun killService() {
        stopRingtone()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
        stopSelf()
    }

    private fun runService(intent: Intent?) {
        actualRingtoneUri =
            RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)

        // Wake the device
        wakeDevice()
        // Show the incoming call screen
        showIncomingCallScreen()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Log.d("FlutterAlarmService", "starting new")
            startForeground(
                notificationID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_REMOTE_MESSAGING
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Log.d("FlutterAlarmService", "starting old")
            startForeground(
                notificationID,
                createNotification()
            )
        } else {
            //TODO sdk < 29
        }
        Log.d(this.javaClass.name, "Trying to startRingtone")
        try {
            startRingtone()
        } catch (e: Exception) {
            Log.d(this.javaClass.name, " runService.StartRingtone => failed to start Ringtone $e")
        }
    }

}