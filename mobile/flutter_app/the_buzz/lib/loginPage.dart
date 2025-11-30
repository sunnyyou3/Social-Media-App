
import 'package:flutter/material.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:the_buzz/welcomeBack.dart';
import 'google_sign_in.dart';
import 'home.dart';

/* Page for displaying a login button for user google sign in
 * Gets ID token and sents it to backend for verifying
 * Sets shared preferences for whenever the user next opens app
 * Stores the session key in shared preferences
 */

class GoogleSignIn extends StatefulWidget {
  const GoogleSignIn({Key? key}) : super(key: key);

  @override
  State<GoogleSignIn> createState() => _GoogleSignInState();
}

class _GoogleSignInState extends State<GoogleSignIn> {
  final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();

  // Method for logging in and verifying token
  // Also stores the session key
  Future signIn() async {
    final user = await GoogleSignInApi.login();
    final SharedPreferences prefs = await _prefs;
    if(user == null){
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Sign in Failed')));
    }else {
      try {
        GoogleSignInAuthentication googleSignInAuthentication = await user.authentication;
        String? token = googleSignInAuthentication.idToken;

        final response = await post(Uri.parse('xxxx/oauth/' + token!));
        if (response.statusCode == 200) {
          final sessionID = response.body;
          print(sessionID);
          if(prefs.getString('sessionID') != sessionID) {
            await prefs.setString('sessionID', sessionID);
          }
          Navigator.of(context).pushReplacement(MaterialPageRoute(
            builder: (context) => Home(user: user, sessionID: sessionID),
          ));
        }
        else{
          throw Exception('Failed to Verify');
        }
      } catch (error) {
        print(error);
      }
     }
    }

    Future checkSignIn() async{
      final SharedPreferences prefs = await _prefs;
      String? signedInBefore = prefs.getString('sessionID');
      if(signedInBefore != null){
        Navigator.of(context).pushReplacement(MaterialPageRoute(
          builder: (context) => welcomeBackPage(sessionID: signedInBefore),
        ));
      }
    }

    @override
  void initState() {
      checkSignIn();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
       home: Container(
         child: Column(
          children:<Widget>[
            const DefaultTextStyle(
              style: TextStyle(
                fontSize: 40.0,
                color: Colors.blueGrey,
              ),
              child: Text(
                'xxxx-13\nThe-Buzz',
              ),
            ),

            Container(
              padding: const EdgeInsets.fromLTRB(119.0, 40.0, 119.0, 40.0),
              decoration: BoxDecoration(
                color: const Color(0x11111111).withOpacity(0.7),
              ),
              child: ElevatedButton.icon(
                onPressed: signIn,
                icon: const Icon(Icons.login),
                label: const Text('Login with Google'),
                style: ElevatedButton.styleFrom(
                  primary: Colors.blue,
                  onPrimary: Colors.black,
                  minimumSize: const Size(80.0,40.0),
                ),
              ),
            ),

          ],
           mainAxisAlignment: MainAxisAlignment.end,
         ),
         decoration: const BoxDecoration(
             image: DecorationImage(
               fit: BoxFit.fill,
               image: NetworkImage('https://cdn.pixabay.com/photo/2017/08/30/01/05/milky-way-2695569_1280.jpg'),
             )
         ),
       ),
    );
  }
}
