import 'delivery_plugin_platform_interface.dart';

class DeliveryPlugin {
  Future<String?> getPlatformVersion() {
    return DeliveryPluginPlatform.instance.getPlatformVersion();
  }

  Future<void> showAlarm({required Map<String, dynamic> message, required String entryPoint}) {
    return DeliveryPluginPlatform.instance.showAlarm(message: message, entryPoint: entryPoint);
  }
}
