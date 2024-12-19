import 'delivery_plugin_platform_interface.dart';

class DeliveryPlugin {
  Future<void> showAlarm({
    required String entryPoint,
    required String channelId,
    required String channelName,
    required String channelDescription,
    required String title,
    required String message,
    String? cancelActionText,
    int? notificationID,
    String? customRingtoneAssetUri,
  }) {
    return DeliveryPluginPlatform.instance.showAlarm(
      entryPoint: entryPoint,
      channelId: channelId,
      channelName: channelName,
      channelDescription: channelDescription,
      title: title,
      message: message,
      cancelActionText: cancelActionText,
      notificationID: notificationID,
      customRingtoneAssetUri: customRingtoneAssetUri,
    );
  }

  Future<void> cancelAlarm() {
    return DeliveryPluginPlatform.instance.cancelAlarm();
  }
}
