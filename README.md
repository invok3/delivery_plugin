# Delivery Plugin

A Flutter plugin that provides full-screen alarm functionality with platform-specific implementations for Android and iOS. This plugin can be triggered by any event source, such as FCM notifications, local notifications, direct calls, or background services.

## Table of Contents
- [Features](#features)
- [Usage Example](#usage-example)
- [Platform Implementation Details](#platform-implementation-details)
  - [Android](#android-)
  - [iOS](#ios-)
- [Critical Tasks](#critical-tasks-)
- [Getting Started](#getting-started)
  - [Installation](#installation)
  - [Configuration](#configuration)
- [Contributing](#contributing)
- [License](#license)

## Features

| Feature                            | Android | iOS | Description                                                            |
|------------------------------------|---------|-----|------------------------------------------------------------------------|
| Full Screen Alarm                  |   ✅   | ❌ | Display full screen alarm view with custom Flutter UI                   |
| Full Screen Notifications          |   ✅   | ❌ | Display full screen alerts for important notifications                  |
| Custom Sound Support               |   ✅   | ❌ | Play custom notification sounds                                         |
| Configurable Notification Channel  |   ✅   | ❌ | Customize notification channel ID, name, and description                |
| Background Service                 |   ✅   | ❌ | Keep service alive for reliable message handling                        |
| Screen Wake Lock                   |   ✅   | ❌ | Wake device screen for critical notifications                           |
| Battery Optimization Bypass        |   ✅   | ❌ | Request ignore battery optimizations                                    |
| System Alert Windows               |   ✅   | ❌ | Show overlays above other apps                                          |
| Foreground Service                 |   ✅   | ❌ | Maintain reliable alarm handling                                        |
| Custom Entry Points                |   ✅   | ❌ | Support custom Flutter entry points for notifications                   |
| Notification Cancellation          |   ✅   | ❌ | Programmatically dismiss notifications                                  |

## Usage Example

```dart
// Initialize the plugin
final deliveryPlugin = DeliveryPlugin();

// Show full-screen alarm with custom configuration
await deliveryPlugin.showAlarm(
  message: {'key': 'value'}, // Any custom data you want to pass to your UI
  entryPoint: 'alarmScreen', // Your custom Flutter entry point
  notificationConfig: {
    'channelId': 'alarm_channel',
    'channelName': 'Alarm Notifications',
    'channelDescription': 'Notifications for important alarms',
    'title': 'Incoming Alarm',
    'message': 'Tap to respond',
    'notificationId': 512, // Optional, defaults to 512
    'customRingtoneAssetUri': 'uri_to_custom_sound' // Optional
  }
);

// Cancel the alarm
await deliveryPlugin.cancelAlarm();
```

This plugin can be integrated with various event sources:
- FCM notifications
- Local notifications
- Direct calls from your app
- Background services
- Any other trigger mechanism

## Platform Implementation Details

### Android 🔧
- Uses Kotlin for native implementation
- Implements `FlutterAlarmService` for reliable background operation

#### Compatibility Status
| Android SDK | Status | Notes |
|-------------|--------|-------|
| SDK 34 (Android 14) | 🤖 | Not tested yet |
| SDK 33 (Android 13) | ✅ | Fully tested and functional |
| SDK 31-32 (Android 12/12L) | ✅ | Fully tested and functional |
| SDK 21-30 | 🤖 | Not tested yet |

### iOS 🔧
- Uses Swift for native implementation
- Basic method channel setup completed

#### Compatibility Status
| iOS Version | Status | Notes |
|-------------|--------|-------|
| iOS 12-17 | ⚠️ | Not tested at all |

- Pending implementations:
  - Alarm handling
  - Notification presentation
  - Background processing
  - Custom sound support
  - Screen wake functionality
- Minimum iOS version: 12.0

## Critical Tasks 🚨

### Android
| Issue | Status | Priority | Description |
|-------|--------|----------|-------------|
| Entry Point Null | ✅ | High | Fixed: Implemented proper cleanup and null safety checks |
| Service Lifecycle | ✅ | Medium | Verified service behavior on Android 13 (SDK 33) |
| Message Parameter Refactor | ✅ | Medium | Implemented configurable notification channel and parameters |

### iOS
| Issue | Status | Priority | Description |
|-------|--------|----------|-------------|
| Basic Implementation | 🔴 | High | Need to implement basic alarm handling functionality |

## Legend
### Status Indicators
> ✅ = Resolved/Functional<br>
> 🔴 = Critical/Blocking<br>
> 🟡 = Important<br>
> 🟢 = In Progress<br>
> 🤖 = Planned for testing<br>
> ⚠️ = Not tested at all

## Getting Started

### Installation

Add this to your package's `pubspec.yaml` file:

```yaml
dependencies:
  delivery_plugin:
    git:
      url: https://github.com/invok3/delivery_plugin.git
      ref: legacy  # For Flutter 3.3.0+ and Dart 3.3.4+
```

### Configuration

#### Android
- Ensure all necessary permissions are added to your `AndroidManifest.xml`:
  - READ_EXTERNAL_STORAGE (for custom sounds)
  - Other required permissions...

#### Version Compatibility
- Main branch: Latest Flutter version
- Legacy branch (`ref: legacy`):
  - Dart: '>=3.3.4 <4.0.0'
  - Flutter: '>=3.3.0'

#### iOS
- Update your `Info.plist` with any required permissions.

## Contributing

Contributions are welcome! Please see the [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

If you find this software useful, a mention or credit in your project would be greatly appreciated. Thank you for supporting open-source development!
