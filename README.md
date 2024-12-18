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

// Show full-screen alarm with custom entry point
await deliveryPlugin.showAlarm(
  message: {'key': 'value'}, // Any custom data you want to pass to your UI
  entryPoint: 'alarmScreen', // Your custom Flutter entry point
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
| SDK 31 (Android 12) | ✅ | Fully tested and functional |
| SDK 32+ (Android 12L+) | 🤖 | Not tested yet |
| SDK 21-30 | 🤖 | Not tested yet |

> 🤖 = Planned for testing

### iOS 🔧
- Uses Swift for native implementation
- Basic method channel setup completed

#### Compatibility Status
| iOS Version | Status | Notes |
|-------------|--------|-------|
| iOS 12-17 | ⚠️ | Not tested at all |

> ⚠️ = Not tested at all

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
| Entry Point Null | 🔴 | High | Entry point becomes null when alarm screen is not properly closed. Need to: <br>- Track when this occurs<br>- Add null safety checks<br>- Implement proper cleanup<br>- Add logging for debugging |
| Service Lifecycle | 🟡 | Medium | Need to verify service behavior across different Android versions |
| Message Parameter Refactor | 🟡 | Medium | Refactor message parameter to influence:<br>- Notification title<br>- Notification message<br>- Alarm type<br>- Alarm sound<br>- Other customizable fields |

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
```

### Configuration

#### Android
- Ensure all necessary permissions are added to your `AndroidManifest.xml`.

#### iOS
- Update your `Info.plist` with any required permissions.

## Contributing

Contributions are welcome! Please see the [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

If you find this software useful, a mention or credit in your project would be greatly appreciated. Thank you for supporting open-source development!
