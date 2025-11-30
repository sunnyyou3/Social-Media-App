import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:the_buzz/postMessage.dart';
import 'package:the_buzz/profile.dart';
import 'package:path/path.dart';
import 'package:the_buzz/shareData.dart';

//final ImagePicker _picker = ImagePicker();
// Pick an image final XFile? image = await _picker.pickImage(source: ImageSource.gallery);
// Capture a photo final XFile? photo = await _picker.pickImage(source: ImageSource.camera);

class ImageFromGalleryEx extends StatefulWidget {
  final type;
  ImageFromGalleryEx(this.type);

  @override
  ImageFromGalleryExState createState() => ImageFromGalleryExState(this.type);
}

class ImageFromGalleryExState extends State<ImageFromGalleryEx> {
  var _image;
  var imagePicker;
  var type;

  ImageFromGalleryExState(this.type);

  @override
  void initState() {
    super.initState();
    imagePicker = new ImagePicker();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
          title: Text(type == ImageSourceType.camera
              ? "Image from Camera"
              : "Image from Gallery")),
      body: Column(
        children: <Widget>[
          SizedBox(
            height: 52,
          ),
          Center(
            child: GestureDetector(
              onTap: () async {
                var source = type == ImageSourceType.camera
                    ? ImageSource.camera
                    : ImageSource.gallery;
                     final pickedFile = await imagePicker.getImage(source: CameraDevice.front);
                /*XFile image = await imagePicker.pickImage(
                    source: source, imageQuality: 50, preferredCameraDevice: CameraDevice.front);*/
                    //test
                     _image = File(pickedFile.path);
                    shareData.fileData = _image;
                    List<int> imageBytes = shareData.fileData.readAsBytesSync();
                    String base64Image = base64Encode(imageBytes);
                    print(base64Image);
                    print("image p");
                setState(() {
                  _image = File(pickedFile.path);
                  shareData.fileData = _image;
                });
              },
              child: Container(
                width: 200,
                height: 200,
                child: _image != null
                    ? Image.file(
                  _image,
                  width: 200.0,
                  height: 200.0,
                  fit: BoxFit.fitHeight,
                )
                    : Container(
                  width: 200,
                  height: 200,
                  child: Icon(
                    Icons.camera_alt,
                    color: Colors.grey[800],
                  ),
                ),
              ),
            ),
          )
        ],
      ),
    );
  }
}