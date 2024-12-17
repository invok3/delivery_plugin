


package delivery.otlub.delivery_plugin

import android.content.Intent
import android.os.Bundle
import android.util.Log
import io.flutter.embedding.android.FlutterActivity

class FlutterAlarmActivity : FlutterActivity() {
    private var entryPoint: String = "flutterAlarmScreen"
    override fun getDartEntrypointFunctionName(): String {
        Log.d("FlutterAlarmActivity", "passed EntryPoint: ${intent.getStringExtra("entryPoint")}")
        Log.d("FlutterAlarmActivity", "static EntryPoint: $entryPoint")
        return intent.getStringExtra("entryPoint") ?: entryPoint
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        //stop service "Flutter Alarm Service"
        val cancelIntent = Intent(this, FlutterAlarmService::class.java)
        cancelIntent.action = "stopService"
        startService(cancelIntent)
        super.onPostCreate(savedInstanceState)
    }
}