package delivery.otlub.delivery_plugin

import android.content.Intent
import android.os.Bundle
import io.flutter.embedding.android.FlutterActivity

class FlutterAlarmActivity : FlutterActivity() {
    var entryPoint: String = "flutterAlarmScreen"
    companion object {
        fun withEntryPoint(entryPoint:String): FlutterAlarmActivity {
            val mMainActivity = FlutterAlarmActivity()
            mMainActivity.entryPoint=entryPoint
            return mMainActivity
        }
    }
    override fun getDartEntrypointFunctionName(): String {
        return entryPoint
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        //stop service "Flutter Alarm Service"
        val intent = Intent(this, FlutterAlarmService::class.java)
        intent.action = "stopService"
        startService(intent)
        super.onPostCreate(savedInstanceState)
    }
}