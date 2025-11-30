import 'dart:convert';

import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';

/* This file does not display anything
 * Does a get to /likes
 * ultimately returns a list
 */
List<Likes> parseFromJson(String str) => List<Likes>.from(json.decode(str));

// using List<Ideas> for parsing from instead of ParseData
List<Likes> parseLikesList(List jsonList) {
  // put into list here
  List<Likes> list = [];
  jsonList.forEach((value) => {list.add(Likes.fromJson(value))});

  return list;
}

String parseToJson(ParseLikes data) => json.encode(data.toJson());

class ParseLikes {
  String mStatus;
  List<Likes> mData;

  ParseLikes({
    required this.mStatus,
    required this.mData,
  });

  factory ParseLikes.fromJson(Map<dynamic, dynamic> json) => ParseLikes(
    mStatus: json["mStatus"],
    mData: parseLikesList(json["mData"]),
  );

  Map<String, dynamic> toJson() => {
    "mStatus": mStatus,
    "mData": List<dynamic>.from(mData.map((x) => x.toJson())),
  };
}

class Likes {
  final int id;
  final String username;

  Likes({
    required this.id,
    required this.username,
  });

  factory Likes.fromJson(Map<dynamic, dynamic> json) => Likes(
    id: json["idea"] as int,
    username: json["username"] as String,
  );

  Map<String, dynamic> toJson() => {
    "id": id,
    "username": username,
  };


}


class getLikes {

  // make an instance of this function so can use it elsewhere
  static getLikes Like = new getLikes();

  static Future<List<Likes>> fetchLikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();

    final response = await get(Uri.parse('xxxx/likes?sessionkey=' + sessionkey));
     if (response.statusCode == 200) {
      ParseLikes pd = ParseLikes.fromJson(json.decode(response.body));
      List<Likes> list1 = pd.mData;

      return list1;
     } else {
       throw Exception('Failed to load Ideas');
     }
  }
}
