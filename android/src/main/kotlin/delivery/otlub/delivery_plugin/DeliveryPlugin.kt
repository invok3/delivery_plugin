package delivery.otlub.delivery_plugin

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.annotation.NonNull
import io.flutter.embedding.android.FlutterActivity

import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result


/** DeliveryPlugin */
class DeliveryPlugin: FlutterPlugin, MethodCallHandler {
  /// The MethodChannel that will the communication between Flutter and native Android
  ///
  /// This local reference serves to register the plugin with the Flutter Engine and unregister it
  /// when the Flutter Engine is detached from the Activity
  private lateinit var channel : MethodChannel
  private lateinit var context : Context

  override fun onAttachedToEngine(flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
    channel = MethodChannel(flutterPluginBinding.binaryMessenger, "delivery_plugin")
    channel.setMethodCallHandler(this)
    context = flutterPluginBinding.applicationContext
  }

  override fun onMethodCall(call: MethodCall, result: Result) {
    when (call.method) {
      "getPlatformVersion" -> {
        result.success("Android ${android.os.Build.VERSION.RELEASE}")
      }
      "showAlarm" -> {
//        val alarmArgs = call.arguments as Map<*, *>
//        val message =alarmArgs["message"] as Map<*, *>
//        val entryPoint = alarmArgs["entryPoint"] as String
//        showAlarm(message, entryPoint)
        val args: List<Any> = call.arguments as List<Any>
        val message = args.first()
        val entryPoint = args.last()
        Log.d("DeliveryPlugin.kt", "message Type: ${message.javaClass.name}")
        Log.d("DeliveryPlugin.kt", "message: ${message}")
        Log.d("DeliveryPlugin.kt", "entryPoint Type: ${entryPoint.javaClass.name}")
        Log.d("DeliveryPlugin.kt", "entryPoint: ${entryPoint}")
        val intent = Intent(context, FlutterAlarmService::class.java).apply {
          putExtra("message", message.toString())
          putExtra("entryPoint", entryPoint.toString())
        }
        if(android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
          Log.d("DeliveryPlugin.kt", "Starting foreground service")
          context.startForegroundService(intent)
        } else {
          Log.d("DeliveryPlugin.kt", "Starting background service") 
          context.startService(intent)
        }
        result.success(null)
      }
      else -> result.notImplemented()
    }
  }

  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    channel.setMethodCallHandler(null)
  }
  private fun showAlarm(message: Map<*, *>, entryPoint: String) {
    val intent = Intent(context, FlutterAlarmActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)

  }
}
