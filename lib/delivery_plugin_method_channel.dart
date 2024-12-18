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
    required Map<String, dynamic> message,
    required String entryPoint,
  }) async {
    await methodChannel.invokeMethod('showAlarm', [
      message,
      entryPoint,
    ]);
  }

  @override
  Future<void> cancelAlarm() async {
    await methodChannel.invokeMethod('cancelAlarm');
  }
}
