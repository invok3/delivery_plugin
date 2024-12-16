import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/material.dart';
import 'dart:async';

import 'package:flutter/services.dart';
import 'package:delivery_plugin/delivery_plugin.dart';

@pragma('vm:entry-point')
Future<void> firebaseMessagingBackgroundHandler(RemoteMessage message) async {
  print('Firebase background message: ${message.toMap()}');
  DeliveryPlugin().showAlarm(
    message: message.toMap(),
    entryPoint: 'flutterAlarmScreen',
  );
}

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  FirebaseMessaging.onBackgroundMessage(firebaseMessagingBackgroundHandler);
  FirebaseMessaging.onMessage.listen((RemoteMessage message) {
    print('Firebase message: ${message.toMap()}');
  });
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  String _platformVersion = 'Unknown';
  final _deliveryPlugin = DeliveryPlugin();
  bool firebaseInitialized = false;

  @override
  void initState() {
    super.initState();
    initPlatformState();
    initFirebase();
  }

  // Platform messages are asynchronous, so we initialize in an async method.
  Future<void> initPlatformState() async {
    String platformVersion;
    // Platform messages may fail, so we use a try/catch PlatformException.
    // We also handle the message potentially returning null.
    try {
      platformVersion = await _deliveryPlugin.getPlatformVersion() ?? 'Unknown platform version';
    } on PlatformException {
      platformVersion = 'Failed to get platform version.';
    }

    // If the widget was removed from the tree while the asynchronous platform
    // message was in flight, we want to discard the reply rather than calling
    // setState to update our non-existent appearance.
    if (!mounted) return;

    setState(() {
      _platformVersion = platformVersion;
    });
  }

  Future<void> initFirebase() async {
    await Firebase.initializeApp();
    FirebaseMessaging.instance.getToken().then((token) {
      print('Firebase token: $token');
    });
    FirebaseMessaging.instance.onTokenRefresh.listen((token) {
      print('Firebase token refreshed: $token');
    });
    setState(() {
      firebaseInitialized = true;
    });
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(
          title: const Text('Plugin example app'),
        ),
        body: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            SizedBox(width: double.maxFinite),
            Text('Running on: $_platformVersion\n'),
            firebaseInitialized
                ? Text('Firebase initialized ${Firebase.app().options.projectId}')
                : CircularProgressIndicator(),
          ],
        ),
      ),
    );
  }
}

@pragma('vm:entry-point')
void flutterAlarmScreen() {
  runApp(
    MaterialApp(
      home: Scaffold(
        body: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text('Flutter Alarm Screen'),
            SizedBox(width: double.maxFinite),
            ElevatedButton(
              onPressed: () {},
              child: Text('cancel alarm'),
            ),
          ],
        ),
      ),
    ),
  );
}
