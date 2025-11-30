import 'package:flutter/material.dart';

import 'google_sign_in.dart';
import 'home.dart';

/* This page gets called only when user has logged on before
 *
 */

class welcomeBackPage extends StatefulWidget {
  final String sessionID;
  const welcomeBackPage({Key? key, required this.sessionID}) : super(key: key);

  @override
  State<welcomeBackPage> createState() => _welcomeBackPageState();
}

class _welcomeBackPageState extends State<welcomeBackPage> {
  Future signIn() async {
    final user = await GoogleSignInApi.login();

    if(user == null){
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Sign in Failed')));
    }else {
      Navigator.of(context).pushReplacement(MaterialPageRoute(
        builder: (context) => Home(user: user, sessionID: widget.sessionID),
      ));
    }
  }

  @override
  void initState() {
    Future.delayed(const Duration(milliseconds: 1000), () {
      signIn();
    });
    super.initState();
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Container(
        child: Column(
          children: const <Widget>[
            DefaultTextStyle(
              style: TextStyle(
                fontSize: 40.0,
                color: Colors.blueGrey,
              ),
              child: Text(
                'Welcome Back\nSigning You In',
              ),
            ),
          ],
          mainAxisAlignment: MainAxisAlignment.center,
        ),
      ),
    );
  }
}
