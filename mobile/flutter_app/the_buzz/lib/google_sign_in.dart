import 'package:google_sign_in/google_sign_in.dart';

/* Deals with Google Sign in
 *
 */
class GoogleSignInApi{
  static final _googleSignIn = GoogleSignIn(
    scopes: ['email', 'profile'],
  );


  static Future<GoogleSignInAccount?> login() => _googleSignIn.signIn();

  static Future logout() => _googleSignIn.disconnect();
  
}
