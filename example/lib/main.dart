import 'package:delivery_plugin_example/firebase_options.dart';
import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/material.dart';
import 'dart:async';

import 'package:delivery_plugin/delivery_plugin.dart';
import 'package:flutter/services.dart';

@pragma('vm:entry-point')
Future<void> firebaseMessagingBackgroundHandler(RemoteMessage message) async {
  // print("onBackgroundMessage => ${message.toMap()}");
  // DeliveryPlugin().showAlarm(
  //   message: message.toMap(),
  //   entryPoint: 'flutterAlarmScreen',
  // );
}

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  bool firebaseInitialized = false;

  @override
  void initState() {
    super.initState();
    initFirebase();
  }

  Future<void> initFirebase() async {
    if (firebaseInitialized) return;
    await Future.delayed(Duration(seconds: 2));
    await Firebase.initializeApp(options: DefaultFirebaseOptions.currentPlatform);
    FirebaseMessaging.instance.getToken().then((token) {
      debugPrint('Firebase token: $token');
    });
    FirebaseMessaging.instance.onTokenRefresh.listen((token) {
      debugPrint('Firebase token refreshed: $token');
    });
    FirebaseMessaging.onBackgroundMessage(firebaseMessagingBackgroundHandler);
    FirebaseMessaging.onMessage.listen((RemoteMessage message) {
      print("onMessage => ${message.toMap()}");
    });
    FirebaseMessaging.onBackgroundMessage(firebaseMessagingBackgroundHandler);
    FirebaseMessaging.onMessage.listen((RemoteMessage message) {
      print("onMessage: ${message.toMap()}");
    });
    FirebaseMessaging.instance.subscribeToTopic('test');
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
            Text('Delivery Plugin Example'),
            firebaseInitialized
                ? Text('Firebase initialized ${Firebase.app().options.projectId}')
                : CircularProgressIndicator(),
            ElevatedButton(
              onPressed: () => DeliveryPlugin().showAlarm(
                entryPoint: 'flutterAlarmScreen',
                channelId: 'channelId',
                channelName: 'channelName',
                channelDescription: 'channelDescription',
                title: 'title',
                message: 'message',
                cancelActionText: 'Skip',
              ),
              child: Text('show alarm'),
            ),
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
              onPressed: () {
                DeliveryPlugin().cancelAlarm();
                SystemNavigator.pop();
              },
              child: Text('cancel alarm'),
            ),
          ],
        ),
      ),
    ),
  );
}
