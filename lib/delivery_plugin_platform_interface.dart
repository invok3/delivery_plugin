import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'delivery_plugin_method_channel.dart';

abstract class DeliveryPluginPlatform extends PlatformInterface {
  /// Constructs a DeliveryPluginPlatform.
  DeliveryPluginPlatform() : super(token: _token);

  static final Object _token = Object();

  static DeliveryPluginPlatform _instance = MethodChannelDeliveryPlugin();

  /// The default instance of [DeliveryPluginPlatform] to use.
  ///
  /// Defaults to [MethodChannelDeliveryPlugin].
  static DeliveryPluginPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [DeliveryPluginPlatform] when
  /// they register themselves.
  static set instance(DeliveryPluginPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }

  Future<void> showAlarm({required Map<String, dynamic> message, required String entryPoint}) {
    throw UnimplementedError('showAlarm() has not been implemented.');
  }
}
