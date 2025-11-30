import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'google_sign_in.dart';
import 'camera.dart';

/* This page displays user info
 * Email and name of user is displayed here
 * User can also log out of the map here
 * Doing so deletes entry from shared preferences
 */

class Profile extends StatefulWidget {
  const Profile({Key? key}) : super(key: key);
  
  @override
  State<Profile> createState() => _ProfileState();
}

class _ProfileState extends State<Profile> {
  final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
  Future userLoggedOut() async{
    final SharedPreferences prefs = await _prefs;
    await prefs.remove('sessionID');
  }
  /*create a method uses the arg type, which bears any values of the ImageSourceType.
  * It opens the ImageFromGalleryEX widget, passing in the image source type to the
  * widget class*/
  void _handleURLButtonPress(BuildContext context, var type) {
    Navigator.push(context,
        MaterialPageRoute(builder: (context) => ImageFromGalleryEx(type)));
  }

  @override
  Widget build(BuildContext context) {
    final user = (ModalRoute.of(context)?.settings.arguments ?? <String, dynamic>{}) as Map;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Welcome'),
      ),
      body: Container(
        child: Column(
          children:<Widget>[
            Center(
              heightFactor: 2.0,
              child: Circlexxxx(
                radius: 40,
                backgroundImage:NetworkImage(user['userPhoto']!),
              ),
            ),

            Text(user['userName']),
            Text(user['userEmail']),
            TextButton(
                onPressed: () async{
                  userLoggedOut();
                  await GoogleSignInApi.logout();
                  Navigator.pushNamed(context, '/login');
                },
                child: Text('Logout')),
            ],
        ),
          color: Colors.grey[600]
      ),
    );
  }
}


