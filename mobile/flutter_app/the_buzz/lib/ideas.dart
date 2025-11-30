import 'dart:async';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:http/http.dart' as http;
import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:the_buzz/parseLikesUtils.dart';
import 'ParseDataUtils.dart';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'getUsers.dart';
import 'parseDislikesUtils.dart';

/* Page to display all ideas and their username
 * Displays ideas with upvote and downvotes
 * Tapping on an idea opens up comments
 * Tapping on upvote and downvote changes its color
 */
class GetIdeas extends StatefulWidget {
  final String sessionID;
  final GoogleSignInAccount user;

  const GetIdeas({Key? key, required this.user, required this.sessionID}) : super(key: key);

  @override
  State<GetIdeas> createState() => _GetIdeasState();
}

class _GetIdeasState extends State<GetIdeas> {
  late Future<List<Ideas>> futureIdeas;
  List Likeslist = [];
  List Dislikeslist = [];

  //Converts a future into a list
  void convertFutureListToList() async {
    Future<List> _futureOfLikesList = getLikes.fetchLikes();
    Future<List> _futureOfDislikesList = getDislikes.fetchDislikes();

    Likeslist = await _futureOfLikesList ;
    Dislikeslist = await _futureOfDislikesList;
  }

  final myController = TextEditingController();
  @override
  void dispose() {
    myController.dispose();
    super.dispose();
  }


  @override
  Widget build(BuildContext context) {
    futureIdeas = GET.fetchIdeas();
    convertFutureListToList();
    return Container(
        child: FutureBuilder<List<Ideas>>(
            future: futureIdeas,
            builder: (context, snapshot) {
              if (snapshot.hasData) {
                return ListView.builder(itemBuilder: (context, int index) {
                  if (index >= snapshot.data!.length)
                    return ListTile( subtitle: Text(""));
                  Ideas idea = snapshot.data![index] as Ideas;
                  return InkWell(
                    key: const Key('TapForComment'),
                    onTap: () async {
                      //Navigates to another route with arguments
                      Navigator.pushNamed(context, '/comment', arguments: {
                        'text': idea.description, 'id': idea.id, 'username': idea.username, 'currentUser': widget.sessionID, 'userEmail': widget.user.email,
                      });
                    },
                    child: Card(
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(15.0),
                      ),
                      color: Colors.white,
                      margin: EdgeInsets.all(5.0),
                      child: displayIdeas(
                          idea: idea.description, id: idea.id, ideaUser: idea.username, likes: Likeslist, dislikes: Dislikeslist, currentUser: widget.user.email, sessionID: widget.sessionID,
                      )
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

class displayIdeas extends StatefulWidget {
  final String idea;
  final int id;
  final String ideaUser;
  final String currentUser;
  final List likes;
  final List dislikes;
  final String sessionID;

  const displayIdeas({
    Key? key,
    required this.idea,
    required this.id,
    required this.ideaUser,
    required this.likes,
    required this.dislikes,
    required this.currentUser,
    required this.sessionID,
  }) : super(key: key);

  @override
  State<displayIdeas> createState() => _displayIdeasState();
}

class _displayIdeasState extends State<displayIdeas> {
  Color upvoteColor = Colors.black;
  Color downvoteColor = Colors.black;
  late String backslashRemovedToken;
  late String id;
  late List<Users> userInfo;


  void checkResponse(Response response){
    if (response.statusCode == 200) {
      print(response.body);
    }
    else{
      print('Like Message failed');
    }
  }
  // Post like
  void postLikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    final response = await http.post(Uri.parse('xxxx/likes?sessionkey=' + sessionkey),
      body: jsonEncode(<String, String>{
        'idea': id,
        'sessionkey': backslashRemovedToken,
      }),
    );
    checkResponse(response);
  }
  // Delete like
  void deleteLikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    final response = await http.delete(Uri.parse('xxxx/likes?sessionkey=' + sessionkey),
      body: jsonEncode(<String, String>{
        'idea': id,
        'sessionkey': backslashRemovedToken,
      }),
    );
    checkResponse(response);
  }

  // post dislike
  void postDislikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    final response = await http.post(Uri.parse('xxxx/Dislikes?sessionkey=' + sessionkey),
      body: jsonEncode(<String, String>{
        'idea': id,
        'sessionkey': backslashRemovedToken,
      }),
    );
    checkResponse(response);
  }

  //delete dislike
  void deleteDislikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    final response = await http.delete(Uri.parse('xxxx/Dislikes?sessionkey=' + sessionkey),
      body: jsonEncode(<String, String>{
        'idea': id,
        'sessionkey': backslashRemovedToken,
      }),
    );
    checkResponse(response);
  }


  @override
  Widget build(BuildContext context) {
    //TODO: SHOULD USE A HASHMAP INSTEAD OF LOOPING, IT'S FASTER
    setState(() {
      //userInfo = getUsers.fetchUsers(widget.ideaUser) as List<Users>;
      for(var like in widget.likes){
        if(like.id == widget.id && like.username == widget.currentUser){
          upvoteColor = Colors.red;
          break;
        }
      }

      for(var dislike in widget.dislikes){
        if(dislike.id == widget.id && dislike.username == widget.currentUser){
          downvoteColor = Colors.blue;
          break;
        }
      }

      String token = widget.sessionID;
      List<String> list = token.split("");
      list.removeAt(0);
      list.removeLast();
      backslashRemovedToken = list.join();
      id = '${widget.id}';
    });
    return ListTile(
      title: Text(widget.idea),
      subtitle: Row(
        mainAxisAlignment: MainAxisAlignment.end,
        children: <Widget>[TextButton(
          style: TextButton.styleFrom(
            primary: Colors.black,
          ),
          onPressed: () {
            //Navigator.pushNamed(context, '/profile', arguments: {'userPhoto': userInfo[0].pictureUrl, 'userEmail': userInfo[0].username, 'userName': userInfo[0].name});
          },
          child: Text(widget.ideaUser),

        )],
      ),

      iconColor: Colors.white,
      trailing: Container(
        width: 100.0,
        child: Row(
            mainAxisAlignment: MainAxisAlignment.end,
            children:<Widget>[
              //Upvote
              IconButton(
                key: const Key('Upvote'),
                onPressed: () {
                  setState(() {
                    if(upvoteColor == Colors.black){
                        postLikes();
                        deleteDislikes();
                        upvoteColor = Colors.red;
                        downvoteColor = Colors.black;
                    }else{
                        upvoteColor = Colors.black;
                        deleteLikes();
                    }
                  });
                },
                icon: Icon(Icons.arrow_upward_sharp),
                color: upvoteColor,
              ),
              //Downvote :c
              IconButton(
                key: const Key('Downvote'),
                onPressed: () {
                  setState(() {
                    if(downvoteColor == Colors.black){
                        downvoteColor = Colors.blue;
                        upvoteColor = Colors.black;
                        postDislikes();
                        deleteLikes();
                    }else{
                        downvoteColor = Colors.black;
                        deleteDislikes();

                    }
                  });
                },
                icon: Icon(Icons.arrow_downward_sharp),
                color: downvoteColor,
              ),
            ]
        ),
      ),
    );
  }

}

