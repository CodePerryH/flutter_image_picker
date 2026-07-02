import 'dart:io';
import 'package:flutter/services.dart';

class NativeImagePicker {
  static const _channel = MethodChannel('com.perry.image_picker/picker');

  static Future<File?> pickImage() async {
    final path = await _channel.invokeMethod<String>('pickImage');
    if (path == null || path.isEmpty) return null;
    return File(path);
  }
}
