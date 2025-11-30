import 'dart:convert';

import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';

/* This file does not display anything
 * Does a get to /ideas
 * ultimately returns a list
 */
List<Ideas> parseFromJson(String str) => List<Ideas>.from(json.decode(str));

//using List<Ideas> for parsing from instead of ParseData
List<Ideas> parseIdeaList(List jsonList) {
  //put into list here
  List<Ideas> list = [];

  jsonList.forEach((value) => {list.add(Ideas.fromJson(value))});

  return list;
}

String parseToJson(ParseData data) => json.encode(data.toJson());

class ParseData {
  String mStatus;
  List<Ideas> mData;

  ParseData({
    required this.mStatus,
    required this.mData,
  });

  factory ParseData.fromJson(Map<String, dynamic> json) => ParseData(
        mStatus: json["mStatus"],
        mData: parseIdeaList(json["mData"]),
      );

  Map<String, dynamic> toJson() => {
        "mStatus": mStatus,
        "mData": List<dynamic>.from(mData.map((x) => x.toJson())),
      };
}

class Ideas {
  final int id;
  final String description;
  final String username;
  final String? link;

  Ideas({
    required this.id,
    required this.description,
    required this.username,
    this.link,
  });

  factory Ideas.fromJson(Map<String, dynamic> json) => Ideas(
        id: json["id"] as int,
        username: json["username"] as String,
        description: json["description"] as String,
      );

  Map<String, dynamic> toJson() => {
        "id": id,
        "username": username,
        "description": description,
      };
}

class GET {

  static Future<List<Ideas>> fetchIdeas() async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();

    final response = await get(Uri.parse('xxxx/ideas?sessionkey=' + sessionkey));
    if (response.statusCode == 200) {

      ParseData pd = ParseData.fromJson(json.decode(response.body));

      List<Ideas> listIdeas = pd.mData;
      print(listIdeas);
      return listIdeas;
    } else {
      throw Exception('Failed to load Ideas hehe');
    }
  }
}
