import 'package:flutter/material.dart';
import 'dart:convert';
import 'package:http/http.dart';

/* Page for editing comments
 * This file contains code that brings up a editing form filled with the original comment
 * Does a put request to comments when user presses submit button
 */
class EditComments extends StatefulWidget {
  const EditComments({Key? key}) : super(key: key);

  @override
  State<EditComments> createState() => _EditCommentsState();
}

class _EditCommentsState extends State<EditComments> {
  // variables
  String sessionkey = "";
  String message = "";
  String idea = "";


  // Method to do a put comment when user wants to update their comment
  void putComment() async {
    String token = sessionkey;
    List<String> list = token.split("");
    list.removeAt(0);
    list.removeLast();
    final String backslashRemovedToken = list.join();

    print(message);
    print(backslashRemovedToken);

    final response = await put(Uri.parse('xxxx/comments'),
      body: jsonEncode(<String, String>{
        'sessionkey': backslashRemovedToken,
        'description': message,
      }),
    );

    if (response.statusCode == 200) {
      print(response.body);
    }
    else{
      print('Post Message failed');
    }
  }

  @override
  Widget build(BuildContext context) {
    // A way to grab arguments from another stateful widget
    // Then call it as comment['name']
    final comment = (ModalRoute.of(context)?.settings.arguments ?? <String, dynamic>{}) as Map;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Creating a Message'),
      ),
      body: Container(
        child: Column(
          children:<Widget>[
            const Text(
              'Message',
              style: TextStyle(
                fontSize: 30.0,
              ),
            ),
            TextFormField(              // Form produces warnings but still works
              onChanged: (val){
                setState(() => {message = val,
                  sessionkey = comment['currentUser'],
                  idea = comment['ideaID']});
              },
              initialValue: comment['comment'],
              decoration: const InputDecoration(
                hintText: 'Enter your message',
                fillColor: Colors.white,
                filled: true,
                focusedBorder: OutlineInputBorder(
                  borderSide: BorderSide(color: Colors.blue, width: 2.0),
                ),
              ),
              key: const Key('Form'),
            ),
            const SizedBox(
              height: 20.0,
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children:<Widget>[
                ElevatedButton(
                  onPressed: () {
                    FocusManager.instance.primaryFocus?.unfocus();
                    putComment();
                    Navigator.pop(context);
                    ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Creating Comment')));
                  },
                  child: const Text('Submit'),
                ),
                ElevatedButton(
                  onPressed: () {
                    Navigator.pop(context);
                  },
                  child: const Text('Cancel'),
                ),
              ],
            ),
          ],
          crossAxisAlignment: CrossAxisAlignment.center,
        ),
        color: Colors.grey[600],
      ),
    );
  }
}


