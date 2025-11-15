# Edge Detector (Android + OpenCV + OpenGL ES) with Web Viewer

## Overview
This project provides a real-time edge-detection application for Android that:
- Acquires video frames from the device camera using Camera1 API and SurfaceTexture
- Transfers NV21 image data to native C++ code via JNI/NDK bridge
- Leverages OpenCV (C++) to decode NV21 → RGB format and execute Canny edge detection algorithm
- Produces and supplies a processed grayscale byte sequence for edge-detected output
- Displays frames via OpenGL ES 2.0 rendering with texture-based drawing
- Achieves approximately 15 FPS performance on standard devices (at 640x480 resolution)
- Enables switching between Raw (RGBA) and Edge (grayscale) visualization modes

A complementary web-based viewer displays a static processed frame in Base64 PNG format with overlaid performance metrics (FPS) and image dimensions.

## Architecture
- **Android (Kotlin)**:
  - CameraRenderer initializes Camera1, configures NV21 format, and employs setPreviewCallbackWithBuffer for frame reception.
  - Each incoming NV21 frame undergoes processing in native code through the JNI interface.
  - GLRenderer uploads either LUMINANCE (grayscale) or RGBA texture data and renders a full display quad.
  - GLTexture manages the OpenGL context and ES 2.0 rendering.
- **Native (C++/OpenCV)**:
  - processFrame: Transforms NV21 → BGR → Grayscale → Canny edge detection → returns grayscale byte sequence.
  - processFrameRGB: Transforms NV21 → RGBA → returns color byte sequence for unprocessed display.
- **Shaders (GLSL)**: Straightforward vertex pass-through and fragment shader that samples texture data.
- **Web (TypeScript)**: Retrieves a Base64-encoded PNG, displays it in an image element, and renders FPS and resolution overlay using DOM manipulation.

## Frame Flow (Android)
1. Camera1 supplies NV21 byte buffers (dimensions: w×h×3÷2) via setPreviewCallbackWithBuffer callback.
2. Kotlin invokes JNI functions with `processFrame(nv21, w, h)` to obtain edge-detected data or `processFrameRGB(nv21, w, h)` for unprocessed color data.
3. C++/OpenCV performs conversion and optional Canny detection, returning the processed byte buffer.
4. Kotlin uploads the buffer to a GL texture:
   - Edge-detected data → GL_LUMINANCE texture (w × h)
   - Unprocessed color data → GL_RGBA texture (w × h)
5. OpenGL renders a full-screen quad displaying the texture.

## JNI
Required function signatures (implemented):
- `jbyteArray processFrame(JNIEnv*, jobject, jbyteArray, jint, jint)` - Executes edge detection processing

Additional function for unprocessed color output:
- `jbyteArray processFrameRGB(JNIEnv*, jobject, jbyteArray, jint, jint)` - Provides color frame output

## Build Instructions (Android)
Prerequisites: Android Studio, Android SDK, NDK components, and OpenCV Android SDK.

1. **Obtain OpenCV SDK**
   - Download the OpenCV Android SDK from https://opencv.org/releases/
   - Identify and note the path to `OpenCV-android-sdk/sdk/native/jni`.

2. **Configure CMake Build System**
   - In Android Studio, establish CMake build parameters so that `OpenCV_DIR` references the path obtained above.
   - Example configuration: `-DOpenCV_DIR="/absolute/path/to/OpenCV-android-sdk/sdk/native/jni"`

3. **Import Project**
   - Import the `project/` directory into Android Studio.
   - Allow Gradle to perform dependency synchronization. Verify NDK and CMake tools are present.

4. **Compile and Deploy**
   - Attach an Android device via USB.
   - Execute the app module build. Upon initial launch, approve Camera permissions when requested.

Notes:
- The app-level `app/CMakeLists.txt` references and invokes `jni/CMakeLists.txt`.
- Alternatively, you can relocate or link OpenCV headers and compiled libraries to `jni/include/opencv` and modify CMake accordingly; however, using `OpenCV_DIR` is the preferred and recommended method.

## Web Viewer
Prerequisites: Node.js installation (required for `npx` command-line tool).

**Build Process**:
- Navigate to `project/web` directory and execute: `npx tsc -p .`
- This command generates `dist/viewer.js` containing compiled JavaScript.

**Execution**:
- Access `project/web/index.html` using your web browser (or run a local HTTP server).
- The viewer retrieves image data from `sample-frame-base64.txt`, renders the image, and displays FPS metrics and resolution information as overlays.

## Screenshots
- Android Edge View: [placeholder]
- Android Raw View: [placeholder]
- Web Viewer: [placeholder]

## Notes
- Performance benchmarks target ~15 FPS at 640×480 resolution. Enlarging the preview resolution should be approached cautiously due to performance constraints.
- The fragment shader efficiently processes both LUMINANCE and RGBA texture formats without requiring conditional branching logic.
- Display orientation and device rotation behaviors vary across platforms; in this implementation, frames are displayed in their native orientation without transformation.
