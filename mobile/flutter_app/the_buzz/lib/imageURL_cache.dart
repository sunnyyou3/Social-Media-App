import 'package:amplify_flutter/amplify_flutter.dart';
import 'package:amplify_auth_cognito/amplify_auth_cognito.dart';
import 'package:amplify_storage_s3/amplify_storage_s3.dart';

class imageURL_cache {
  //privite constructor
  imageURL_cache._privateConstructor();
  static final imageURL_cache _instance = imageURL_cache._privateConstructor();
  Map<String, String> urlCache = Map();//map(key, url)

  Future<String?> getUrl(String imageKey) async {
    //set url by using urlcache
    String? url = urlCache[imageKey];
    //if it's null, geting url form amplify sotrage and setting in urlcache
    if (url == null) {
      try {
        url = (await Amplify.Storage.getUrl(key: imageKey)).url;
        urlCache[imageKey] = url!;
      } catch (e) {
        print('urlcache error');//otherwise print error
      }
    }
    return url;//otheriwise ruturn url
  }
}
