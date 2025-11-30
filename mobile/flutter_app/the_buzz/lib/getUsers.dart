import 'dart:convert';

import 'package:http/http.dart';
import 'package:shared_preferences/shared_preferences.dart';

/* This file does not display anything
 * Does a get to /likes
 * ultimately returns a list
 */
List<Users> parseFromJson(String str) => List<Users>.from(json.decode(str));

// using List<Ideas> for parsing from instead of ParseData
List<Users> parseUsersList(List jsonList) {
  // put into list here
  List<Users> list = [];
  jsonList.forEach((value) => {list.add(Users.fromJson(value))});

  return list;
}

String parseToJson(ParseLikes data) => json.encode(data.toJson());

class ParseLikes {
  String mStatus;
  List<Users> mData;

  ParseLikes({
    required this.mStatus,
    required this.mData,
  });

  factory ParseLikes.fromJson(Map<dynamic, dynamic> json) => ParseLikes(
    mStatus: json["mStatus"],
    mData: parseUsersList(json["mData"]),
  );

  Map<String, dynamic> toJson() => {
    "mStatus": mStatus,
    "mData": List<dynamic>.from(mData.map((x) => x.toJson())),
  };
}

class Users {
  final String username;
  final String email;
  final String name;
  final String pictureUrl;
  final String locale;
  final String familyName;
  final String givenName;


  Users({
    required this.username,
    required this.email,
    required this.name,
    required this.pictureUrl,
    required this.locale,
    required this.familyName,
    required this.givenName,
  });

  factory Users.fromJson(Map<dynamic, dynamic> json) => Users(
    username: json["username"] as String,
    email: json["email"] as String,
    name: json["name"] as String,
    pictureUrl: json["pictureUrl"] as String,
    locale: json["locale"] as String,
    familyName: json["familyName"] as String,
    givenName: json["givenName"] as String,
  );

  Map<String, dynamic> toJson() => {
    "username": username,
    "email": email,
    "name": name,
    "pictureUrl": pictureUrl,
    "locale": locale,
    "familyName": familyName,
    "givenName": givenName,
  };


}

class getUsers {

  // make an instance of this function so can use it elsewhere

  static Future<List<Users>> fetchUsers(String username) async {
    final Future<SharedPreferences> _prefs = SharedPreferences.getInstance();
    final SharedPreferences prefs = await _prefs;
    String? sessionkey = prefs.getString('sessionID');
    String? token = prefs.getString('sessionID');
    List<String> list = token!.split("");
    list.removeAt(0);
    list.removeLast();
    sessionkey = list.join();

    final response = await get(Uri.parse('xxxx/buzzusers/' + username + '?sessionkey=' + sessionkey));
    bool var_name = true;
    //response.statusCode == 200
    if (var_name) {
      ParseLikes pd = ParseLikes.fromJson(json.decode(response.body));
      List<Users> User = pd.mData;

      return User;
    } else {
      throw Exception('Failed to load Ideas hehe');
    }
  }
}
