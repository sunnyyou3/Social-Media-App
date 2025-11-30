import 'dart:convert';

import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';

/* This file does not display anything
 * Does a get to /comments
 * ultimately returns a list
 */
List<Comments> parseFromJson(String str) => List<Comments>.from(json.decode(str));

List<Comments> parseCommentsList(List jsonList) {
  //put into list here
  List<Comments> list = [];
  jsonList.forEach((value) => {list.add(Comments.fromJson(value))});

  return list;
}

String parseToJson(ParseData data) => json.encode(data.toJson());

class ParseData {
  String mStatus;
  List<Comments> mData;

  ParseData({
    required this.mStatus,
    required this.mData,
  });

  factory ParseData.fromJson(Map<String, dynamic> json) => ParseData(
    mStatus: json["mStatus"],
    mData: parseCommentsList(json["mData"]),
  );

  Map<String, dynamic> toJson() => {
    "mStatus": mStatus,
    "mData": List<dynamic>.from(mData.map((x) => x.toJson())),
  };
}

class Comments {
  final int id;
  final int idea;
  final String username;
  final String description;

  Comments({
    required this.id,
    required this.idea,
    required this.username,
    required this.description,
  });

  factory Comments.fromJson(Map<String, dynamic> json) => Comments(
    id: json["id"] as int,
    idea: json["idea"] as int,
    username: json["username"] as String,
    description: json["description"] as String,
  );

  Map<String, dynamic> toJson() => {
    "id": id,
    "idea": idea,
    "username": username,
    "description": description,
  };
}

class getComments{

  static Future<List<Comments>> fetchComments(int id) async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    String? ideaID = id.toString();

    final response = await get(Uri.parse('xxxx/comments?sessionkey=' + sessionkey + '&idea=' + ideaID));


    if (response.statusCode == 200) {
      ParseData pd = ParseData.fromJson(json.decode(response.body));

      List<Comments> listComments = pd.mData;

      return listComments;
    } else {
      throw Exception('Failed to load Comments');
    }
  }
}
