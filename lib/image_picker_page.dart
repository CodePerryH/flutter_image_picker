import 'dart:io';

import 'package:flutter/material.dart';

import 'src/native_image_picker.dart';

class ImagePickerPage extends StatefulWidget {
  const ImagePickerPage({super.key});

  @override
  State<ImagePickerPage> createState() => _ImagePickerPageState();
}

class _ImagePickerPageState extends State<ImagePickerPage> {
  File? _image;

  Future<void> _pickImage() async {
    final image = await NativeImagePicker.pickImage();
    if (image != null) {
      setState(() => _image = image);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('选择图片')),
      body: Center(
        child: _image != null
            ? Padding(
                padding: const EdgeInsets.all(16),
                child: ClipRRect(
                  borderRadius: BorderRadius.circular(12),
                  child: Image.file(_image!, fit: BoxFit.cover),
                ),
              )
            : const Text('请从相册中选择一张图片',
                style: TextStyle(fontSize: 16, color: Colors.grey)),
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _pickImage,
        icon: const Icon(Icons.photo_library),
        label: const Text('打开相册'),
      ),
    );
  }
}
