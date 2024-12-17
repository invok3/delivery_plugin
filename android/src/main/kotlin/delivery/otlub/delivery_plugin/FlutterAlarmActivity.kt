package delivery.otlub.delivery_plugin

import android.content.Intent
import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity

class FlutterAlarmActivity : FlutterActivity() {
    override fun getDartEntrypointFunctionName(): String {
        val x: String? = intent.getStringExtra("entryPoint")
        if (x.isNullOrEmpty()) {
            throw IllegalArgumentException("Entrypoint Can Not Be Empty or Null!")
        }
        return "$x"
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        //stop service "Flutter Alarm Service"
        val cancelIntent = Intent(this, FlutterAlarmService::class.java)
        cancelIntent.action = "stopService"
        startService(cancelIntent)
        super.onPostCreate(savedInstanceState)
    }
}