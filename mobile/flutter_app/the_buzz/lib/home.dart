import 'package:flutter/material.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'ideas.dart';

/* Primary page to display profile buttons, and post a message button
 * Also calls GetIdeas to display ideas
 */
class Home extends StatefulWidget {
  final GoogleSignInAccount user;
  final String sessionID;
  Home({
    Key? key,
    required this.user, required this.sessionID,
  }) : super(key: key);

  @override
  State<Home> createState() => _HomeState();
}

class _HomeState extends State<Home> {

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Center(child: Text('The Buzz')),
        leading: IconButton(
          onPressed: () {
            Navigator.pushNamed(context, '/profile', arguments: {'userPhoto': widget.user.photoUrl, 'userEmail': widget.user.email, 'userName': widget.user.displayName});
          },
          icon: const Icon(Icons.account_circle_sharp),
        ),
        actions:<Widget>[ IconButton(
            onPressed: ()    async {
                await Navigator.pushNamed(context, '/postM', arguments: {'user': widget.user, 'currentUser': widget.sessionID});
                setState(() {

                });
                },
            key: const Key('NewMSGButton'),
            icon: const Icon(Icons.post_add),
            color: Colors.white
        )],
      ),
      body: GetIdeas(user: widget.user, sessionID: widget.sessionID),  //Call to get ideas
    );
  }
}
