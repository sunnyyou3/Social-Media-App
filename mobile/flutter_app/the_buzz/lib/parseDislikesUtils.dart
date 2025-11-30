import 'dart:convert';

import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';

/* This file does not display anything
 * Does a get to /Dislikes
 * ultimately returns a list
 */
List<Dislikes> parseFromJson(String str) => List<Dislikes>.from(json.decode(str));

List<Dislikes> parseDislikesList(List jsonList) {
  //put into list here
  List<Dislikes> list = [];
  jsonList.forEach((value) => {list.add(Dislikes.fromJson(value))});

  return list;
}

String parseToJson(ParseLikes data) => json.encode(data.toJson());

class ParseLikes {
  String mStatus;
  List<Dislikes> mData;

  ParseLikes({
    required this.mStatus,
    required this.mData,
  });

  factory ParseLikes.fromJson(Map<dynamic, dynamic> json) => ParseLikes(
    mStatus: json["mStatus"],
    mData: parseDislikesList(json["mData"]),
  );

  Map<String, dynamic> toJson() => {
    "mStatus": mStatus,
    "mData": List<dynamic>.from(mData.map((x) => x.toJson())),
  };
}

class Dislikes {
  final int id;
  final String username;

  Dislikes({
    required this.id,
    required this.username,
  });

  factory Dislikes.fromJson(Map<dynamic, dynamic> json) => Dislikes(
    id: json["idea"] as int,
    username: json["username"] as String,
  );

  Map<String, dynamic> toJson() => {
    "id": id,
    "username": username,
  };
}

class getDislikes {
  static Future<List<Dislikes>> fetchDislikes() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();
    final response = await get(Uri.parse('xxxx/Dislikes?sessionkey=' + sessionkey));
     if (response.statusCode == 200) {
      ParseLikes pd = ParseLikes.fromJson(json.decode(response.body));
      List<Dislikes> list1 = pd.mData;

      return list1;
     } else {
       throw Exception('Failed to load Dislikes');
     }
  }
}
