package delivery.otlub.delivery_plugin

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
}