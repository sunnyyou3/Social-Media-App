import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:http/http.dart';
import 'package:the_buzz/parseCommentsUtils.dart';

/* Page for comments
 * This file contains code that displays the original idea with its message and username
 * Then it calls getComments to obtain comments identical to the id of the idea
 * and prints out the comments
 */

class Comment extends StatefulWidget {
  const Comment({Key? key}) : super(key: key);

  @override
  State<Comment> createState() => _CommentState();
}

class _CommentState extends State<Comment> {
  // Variables
  late Future<List<Comments>> futureIdeas;
  String sessionkey = "";
  String comment = "";
  late String id = "";

  // Method to post a comment
  Future postComment() async {
    // The next five lines cleans up the hidden elements within the string sessionkey
    String token = sessionkey;
    List<String> list = token.split("");
    list.removeAt(0);
    list.removeLast();
    final String backslashRemovedToken = list.join();

    final response = await post(Uri.parse('xxxx/comments'),
      body: jsonEncode(<String, String>{
        'idea': id,
        'sessionkey': backslashRemovedToken,
        'description': comment,
      }),
    );
    if (response.statusCode == 200) {
      print(response.body);
    }
    else{
      print('Post Message failed');
    }
  }

  //Build the comments page
  @override
  Widget build(BuildContext context) {
    final titles = (ModalRoute.of(context)?.settings.arguments ?? <String, dynamic>{}) as Map;
    futureIdeas = getComments.fetchComments(titles['id']);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Comment'),
      ),
      body: Container(
        color: Colors.grey[600],
        child: Column(
          children: <Widget>[
            OrigianlIdea(titles['text'], titles['username']),
            Expanded(
              // Call to displayComments with the follow parameters
                child: displayComments(
                  futureIdeas: futureIdeas,
                  currentUser: titles['currentUser'],
                  ideaID: titles['id'],
                  userEmail: titles['userEmail'],)

            ),
          ],
        ),
      ),
      bottomSheet: Row(
        children: <Widget>[
          Expanded(
            // Form produces warnings but still works
            child: TextFormField(
              key: const Key('CommentBox'),
              onChanged: (val){
                setState(() => {
                  comment = val,
                  id = '${titles['id']}',
                  sessionkey = titles['currentUser'],
                }
                );
              },
              decoration: const InputDecoration(
                hintText: 'Enter your comment here',
                fillColor: Colors.white,
                filled: true,
                focusedBorder: OutlineInputBorder(
                  borderSide: BorderSide(color: Colors.blue, width: 2.0),
                ),
              ),
            ),
          ),
          IconButton(
            key: const Key('PostCommentButton'),
            color: Colors.blue,
            splashColor: Colors.blueGrey,
            onPressed: () async {
              FocusManager.instance.primaryFocus?.unfocus();
              await postComment();
              ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Creating Message')));
              setState(() {

              });
            },
            icon: Icon(Icons.add_comment)),
        ],
      ),
    );
  }
}

//Widget to print out the original idea
Widget OrigianlIdea(String title, String username){
  return Card(
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(5.0),
      ),
      color: Colors.white,
      margin: EdgeInsets.all(5.0),
      child: ListTile(
        title: Text(title),
        subtitle: Text(username),
      ),
    );
}

//Class to print out all comments associated with a idea
class displayComments extends StatefulWidget {
  final futureIdeas;
  final String currentUser;
  final String userEmail;
  final int ideaID;
  const displayComments({Key? key, required this.futureIdeas, required this.currentUser, required this.ideaID, required this.userEmail}) : super(key: key);

  @override
  State<displayComments> createState() => _displayCommentsState();
}

class _displayCommentsState extends State<displayComments> {
  @override
  Widget build(BuildContext context) {
    return Container(
        child: FutureBuilder<List<Comments>>(
            future: widget.futureIdeas,
            builder: (context, snapshot) {
              if (snapshot.hasData) {
                return ListView.builder(itemBuilder: (context, int index) {
                  if (index >= snapshot.data!.length)
                    return ListTile( subtitle: Text(""));
                  Comments comment = snapshot.data![index] as Comments;
                  return  Card(
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(15.0),
                    ),
                    color: Colors.orangeAccent,
                    margin: EdgeInsets.all(5.0),
                    child: ListTile(
                      title: Text(comment.description),
                      subtitle: Text(comment.username),
                      iconColor: Colors.white,
                      trailing: Container(
                        width: 100.0,
                        child: Row(
                            mainAxisAlignment: MainAxisAlignment.end,
                            children:<Widget>[
                                IconButton(       //Upvote
                                onPressed: () {
                                  //Check if the current user is the same as the creator of the comment
                                  //If identical, allow current user to edit the comment
                                  if(widget.userEmail == comment.username) {
                                    Navigator.pushNamed(context, '/editcomment',
                                        arguments: {'comment': comment.description, 'id': widget.ideaID, 'currentUser': widget.currentUser});
                                  }else{
                                    ScaffoldMessenger.of(context).showSnackBar(SnackBar(
                                        content: Text('This Comment Belongs to ' + comment.username)
                                    ));
                                  }
                                },
                                  //To make life easier for the user
                                  //adjust color of edit tool depending on whether current user is the same as the creator of the comment
                                icon: Icon(Icons.edit),
                                  color: widget.userEmail == comment.username ? Colors.black : Colors.orangeAccent,
                              ),
                              ]
                        ),
                      ),
                    ),
                  );
                });
              } else if (snapshot.hasError) {
                return Text('${snapshot.error}');
              }
              return const CircularProgressIndicator();
            }),
        color: Colors.grey[600]
    );
  }
}
