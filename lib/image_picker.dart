/// Image Picker plugin.
///
/// Provides a Flutter page for picking images from the native
/// device gallery via a platform MethodChannel.
library image_picker;

import 'package:go_router/go_router.dart';

// Only import what the GoRoute needs; export everything for consumers.
import 'image_picker_page.dart';

export 'image_picker_page.dart';
export 'src/native_image_picker.dart';

/// go_router route for the Image Picker page.
final imagePickerRoute = GoRoute(
  path: '/image-picker',
  builder: (context, state) => const ImagePickerPage(),
);
