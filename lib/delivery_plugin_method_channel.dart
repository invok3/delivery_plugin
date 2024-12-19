import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';
import 'delivery_plugin_platform_interface.dart';

/// An implementation of [DeliveryPluginPlatform] that uses method channels.
class MethodChannelDeliveryPlugin extends DeliveryPluginPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('delivery_plugin');

  @override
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
  }) async {
    await methodChannel.invokeMethod('showAlarm', [
      entryPoint,
      channelId,
      channelName,
      channelDescription,
      title,
      message,
      cancelActionText,
      notificationID,
      customRingtoneAssetUri,
    ]);
  }

  @override
  Future<void> cancelAlarm() async {
    await methodChannel.invokeMethod('cancelAlarm');
  }
}
