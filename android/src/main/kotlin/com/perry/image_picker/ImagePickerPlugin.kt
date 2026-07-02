package com.perry.image_picker

import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodChannel
import java.io.File

class ImagePickerPlugin : FlutterPlugin, ActivityAware {
    private val CHANNEL = "com.perry.image_picker/picker"

    private var channel: MethodChannel? = null
    private var activityBinding: ActivityPluginBinding? = null
    private var pendingResult: MethodChannel.Result? = null

    private var pickImageLauncher: androidx.activity.result.ActivityResultLauncher<Intent>? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel = MethodChannel(binding.binaryMessenger, CHANNEL)
        channel?.setMethodCallHandler { call, result ->
            if (call.method == "pickImage") {
                pendingResult = result
                openGallery()
            } else {
                result.notImplemented()
            }
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel?.setMethodCallHandler(null)
        channel = null
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activityBinding = binding

        pickImageLauncher = binding.activity.activityResultRegistry.register(
            "image_picker_launcher",
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                result.data?.data?.let { uri ->
                    val path = copyImageToCache(uri)
                    pendingResult?.success(path)
                    return@register
                }
            }
            pendingResult?.success(null)
        }
    }

    override fun onDetachedFromActivityForConfigChanges() {
        onDetachedFromActivity()
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        onAttachedToActivity(binding)
    }

    override fun onDetachedFromActivity() {
        pickImageLauncher?.unregister()
        pickImageLauncher = null
        activityBinding = null
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        pickImageLauncher?.launch(intent)
    }

    private fun copyImageToCache(uri: Uri): String? {
        return try {
            val context = activityBinding?.activity ?: return null
            val inputStream = context.contentResolver.openInputStream(uri)
            val file = File(context.cacheDir, "picked_image_${System.currentTimeMillis()}.jpg")
            file.outputStream().use { output ->
                inputStream?.copyTo(output)
            }
            inputStream?.close()
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
