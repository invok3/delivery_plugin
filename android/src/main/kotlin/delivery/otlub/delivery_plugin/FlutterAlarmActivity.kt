package delivery.otlub.delivery_plugin

import android.content.Intent
import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity
import android.view.WindowManager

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or android.R.attr.showWhenLocked or android.R.attr.turnScreenOn

        )
        // Your activity setup code
    }
}