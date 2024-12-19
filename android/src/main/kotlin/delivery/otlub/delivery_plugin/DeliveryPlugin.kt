package delivery.otlub.delivery_plugin


import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import androidx.annotation.NonNull
import androidx.annotation.RequiresApi

import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import java.io.Serializable


/** DeliveryPlugin */
class DeliveryPlugin : FlutterPlugin, MethodCallHandler {
    private lateinit var channel: MethodChannel
    private lateinit var context: Context

    override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(flutterPluginBinding.binaryMessenger, "delivery_plugin")
        channel.setMethodCallHandler(this)
        context = flutterPluginBinding.applicationContext
        askForPermissions()
    }

    override fun onMethodCall(call: MethodCall, result: Result) {
        when (call.method) {
            "getPlatformVersion" -> {
                result.success("Android ${Build.VERSION.RELEASE}")
            }

            "showAlarm" -> {
                // if service is running, return success
                if(FlutterAlarmService.isRunning){
                    Log.d(this.javaClass.name, "Service is already running")
                    result.success(null)
                    return
                }
                FlutterAlarmService.isRunning=true

                val args: Any = call.arguments
                if (args !is List<*>) {
                    Log.d(this.javaClass.name, "Type Mismatch: List of args expected!")
                    result.error("Type Mismatch", "List of args expected!", null)
                    return
                }
                if (args.count() < 6) {
                    Log.d(
                        this.javaClass.name,
                        "Invalid arguments: Refer to the documentation for more information!"
                    )
                    result.error(
                        "Invalid arguments",
                        "Refer to the documentation for more information!",
                        null
                    )
                    return
                }
                if (args.count() > 9) {
                    Log.d(
                        this.javaClass.name,
                        "Too many arguments: Refer to the documentation for more information!"
                    )
                    result.error(
                        "Too many arguments",
                        "Refer to the documentation for more information!",
                        null
                    )
                    return
                }

                val entryPoint = args[0]
                if (entryPoint !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (entryPoint) String expected ${entryPoint?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                val channelId = args[1]
                if (channelId !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (channelId) String expected ${channelId?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                val channelName = args[2]
                if (channelName !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (channelName) String expected ${channelName?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                val channelDescription = args[3]
                if (channelDescription !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (channelDescription) String expected ${channelDescription?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                val title = args[4]
                if (title !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (title) String expected ${title?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                val message = args[5]
                if (message !is String) {
                    Log.d(
                        this.javaClass.name,
                        "Type Mismatch: (message) String expected ${message?.javaClass?.name} Found!"
                    )
                    result.error("Type Mismatch", "String expected!", null)
                    return
                }

                var cancelActionText:String? = null
                if(args.count() > 6){
                    val cancelActionTextOverride = args[6]
                    if(cancelActionTextOverride is String){
                        cancelActionText=cancelActionTextOverride
                    }
                }

                var notificationID = 512
                if (args.count() > 7) {
                    val notificationIdOverride = args[7]
                    if (notificationIdOverride is Int) {
                        notificationID = notificationIdOverride
                    }
                }

                var customRingtoneAssetUri: String? = null
                if (args.count() > 8) {
                    val customRingtoneAssetUriOverride = args[8]
                    if (customRingtoneAssetUriOverride is String) {
                        customRingtoneAssetUri = customRingtoneAssetUriOverride
                    }
                }

                val intent = Intent(context, FlutterAlarmService::class.java).apply {
                    putExtra("entryPoint", entryPoint)
                    putExtra("channelId", channelId)
                    putExtra("channelName", channelName)
                    putExtra("channelDescription", channelDescription)
                    putExtra("title", title)
                    putExtra("message", message)
                    putExtra("cancelActionText", cancelActionText)
                    putExtra("notificationID", notificationID)
                    putExtra("customRingtoneAssetUri", customRingtoneAssetUri)

                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }


                result.success(null)
            }

            "cancelAlarm" -> {
                val cancelIntent = Intent(context, FlutterAlarmService::class.java)
                cancelIntent.action = "stopService"
                context.startService(cancelIntent)
                result.success(null)
            }

            else -> result.notImplemented()
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun isIgnoringBatteryOptimizations(): Boolean {
        val powerManager: PowerManager =
            context.getSystemService(Application.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    private fun requestBatteryOptimization() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !isIgnoringBatteryOptimizations()) {
            Log.d("DeliveryPlugin", "Try to ask for Battery Permission!")
            val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            intent.data = Uri.parse("package:" + context.packageName)
            intent.addFlags(FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    private fun askForPermissions() {
        requestBatteryOptimization()
    }

}
