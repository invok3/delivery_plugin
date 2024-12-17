import 'delivery_plugin_platform_interface.dart';

class DeliveryPlugin {
  Future<void> showAlarm({required Map<String, dynamic> message, required String entryPoint}) {
    return DeliveryPluginPlatform.instance.showAlarm(message: message, entryPoint: entryPoint);
  }

  Future<void> cancelAlarm() {
    return DeliveryPluginPlatform.instance.cancelAlarm();
  }
}
