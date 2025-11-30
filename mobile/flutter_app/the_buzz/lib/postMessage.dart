import 'package:flutter/material.dart';
import 'dart:convert';
import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:the_buzz/profile.dart';
import 'package:the_buzz/shareData.dart';
import 'camera.dart';
import 'dart:convert';
import 'dart:io';
import 'package:path/path.dart';

/* This page displays a form for posting a new message
 * Has two buttons, submit and cancel.
 * calls postM() on submit to post the new message
 */

enum ImageSourceType { gallery, camera }//hold image source types, gallery, and camera

class PostMessage extends StatefulWidget {
  const PostMessage({Key? key}) : super(key: key);

  @override
  State<PostMessage> createState() => _PostMessageState();
}

class _PostMessageState extends State<PostMessage> {

  final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
  late final String sessionkey;
  String message = "";

  void postM() async {
    // The next five lines cleans up the hidden elements within the string sessionkey
    String token = sessionkey;
    List<String> list = token.split("");
    list.removeAt(0);
    list.removeLast();
    final String backslashRemovedToken = list.join();
    //convert file data to base 64
    List<int> imageBytes = shareData.fileData.readAsBytesSync();
    String base64Image = base64Encode(imageBytes);
    //find the fileName for the file
    String fileName = basename(shareData.fileData.path);
    //find the fileType for the file
    String fileType = extension(shareData.fileData.path);

    final response = await post(Uri.parse('xxxx/ideas'),
      body: jsonEncode(<String, String>{
        'sessionkey': backslashRemovedToken,
        'description': message,
        'fileName': fileName,
        'link': base64Image,
        'fileType': fileType,
      }),
      headers: <String, String>{
        'Content-Type': 'application/json',
      },
    );

    if (response.statusCode == 200) {
      print(response.body);
      print(response);
    }
    else{
      print('Post Message failed');
    }
  }

  Future getKey() async {
        final SharedPreferences prefs = await _prefs;
        sessionkey = await prefs.getString('sessionID')!;
  }
  
  void _handleURLButtonPress(BuildContext context, var type) {    
    Navigator.push(context,        
    MaterialPageRoute(builder: (context) => ImageFromGalleryEx(type))).then((n) {            
      postM();        
    });  
  }

  /*void _handleURLButtonPress(BuildContext context, var type) {
    Navigator.push(context,
        MaterialPageRoute(builder: (context) => ImageFromGalleryEx(type)));
  }*/

  @override
  Widget build(BuildContext context) {
    final user = (ModalRoute.of(context)?.settings.arguments ?? <String, dynamic>{}) as Map;
    getKey();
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
            // Form produces warnings but still works
            TextFormField(
            onChanged: (val){
                setState(() => {message = val});
              },
              decoration: const InputDecoration(
                /*suffixIcon: IconButton(
                  icon: Icon(Icons.photo), onPressed: () { _handleURLButtonPress(context, ImageSourceType.gallery); },
                ),*/
                hintText: 'Enter your message',
                fillColor: Colors.white,
                filled: true,
                focusedBorder: OutlineInputBorder(
                  borderSide: BorderSide(color: Colors.blue, width: 2.0),
                ),
              ),
            key: const Key('Form'),
            ),
            MaterialButton(
                color: Colors.blue,
                child: Text(
                  "Image/camera",
                  style: TextStyle(
                      color: Colors.white70, fontWeight: FontWeight.bold),
                ),
                onPressed: () {
                  _handleURLButtonPress(context, ImageSourceType.gallery);
                  //postM();
                }),
            MaterialButton(
              color: Colors.blue,
              child: Text(
                "Pick Image from Camera",
                style: TextStyle(
                    color: Colors.white70, fontWeight: FontWeight.bold),
              ),
              onPressed: () {
                _handleURLButtonPress(context, ImageSourceType.camera);
                //postM();
              },),
            const SizedBox(
              height: 20.0,
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                children:<Widget>[
                  ElevatedButton(
                    onPressed: () {
                      //postM();
                      Navigator.pop(context);
                      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Creating Message')));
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


