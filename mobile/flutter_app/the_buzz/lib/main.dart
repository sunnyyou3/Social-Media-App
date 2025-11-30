 import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:the_buzz/editComment.dart';
import 'package:the_buzz/welcomeBack.dart';
import 'postMessage.dart';
import 'comment.dart';
import 'profile.dart';
import 'loginPage.dart';
// call the function MyApp
void main() => runApp(const MyApp());

// Method for hot reloading
class MyApp extends StatefulWidget {
  const MyApp({Key? key}) : super(key: key);
  @override
  _MyAppState createState() => _MyAppState();
}

// UI
class _MyAppState extends State<MyApp> {

  @override
  Widget build(BuildContext context) {
      return MaterialApp(
        // routes for the app
      home: GoogleSignIn(),
      routes: {
        '/postM': (context) => PostMessage(),
        '/comment': (context) => Comment(),
        '/login': (context) => GoogleSignIn(),
        '/profile': (context) => Profile(),
        '/editcomment': (context) => EditComments(),

      },

    );
  }
}
