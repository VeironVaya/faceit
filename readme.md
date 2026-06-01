FaceIt — Final Report

Authors: Project owner
Date: 2026-06-01

**Abstract**
This document is a concise technical report describing the digital-image-processing pipeline implemented in the FaceIt Android application. The implementation detects and highlights facial anomaly regions by applying classical image-processing transforms: grayscale conversion, local smoothing, difference-based anomaly detection, binary segmentation, morphological filtering, and overlay visualization. The report summarises algorithms, parameters, implementation details, usage, limitations, and recommendations for improvement.

**1. Problem Statement**
Identify areas on a facial image that differ locally from surrounding texture (potential skin anomalies), produce a binary mask of those areas, compute a simple anomaly score, and produce a visualization overlay on the original image.

**2. Implementation Summary**
- Input: camera capture or gallery image; rotated according to EXIF and scaled to 512×512 (see `CaptureScreen`).
- Pipeline (implemented in code):
	1. Grayscale conversion (`ImageProcessor.toGrayscale()`).
	2. Local smoothing using a 3×3 mean filter (`ImageProcessor.gaussianBlur()`).
	3. Anomaly map via absolute difference: `abs(grayscale - blurred)` with pixel differences > 20 marked as foreground (`ImageProcessor.detectAnomalyDifference()`).
	4. Binary mask/post-processing: morphological filtering (`ImageProcessor.morphologyOpening()` implemented as dilation then erosion) to reduce noise.
	5. Anomaly scoring: percentage of foreground pixels (`ImageProcessor.calculateAnomalyScore()`).
	6. Visualization: semi-transparent red overlay blended at mask locations (`ImageProcessor.createOverlay()`).

**3. Algorithmic Details**
- Grayscale: luminance approximation using Y = 0.299 R + 0.587 G + 0.114 B.
- Blur: implemented as a 3×3 averaging kernel (mean filter). Complexity O(N) per pixel with constant neighborhood size.
- Difference thresholding: difference > 20 → foreground. This threshold is currently hard-coded.
- Binary thresholding function exists with default threshold value 110 (`ImageProcessor.threshold()`), though the pipeline uses the difference-based mask and morphological opening instead.
- Morphological operations: 3×3 neighborhood erosion/dilation implemented by checking neighbors' 0/255 values.
- Overlay blending: overlays use alpha = 120 (approx 47% opacity) with an `blendColors()` helper performing simple alpha compositing.

**4. Implementation Locations**
- Core image-processing: `app/src/main/java/com/example/faceit/helper/ImageProcessor.kt`
- Pipeline orchestration: `app/src/main/java/com/example/faceit/feature/processing/ProcessingScreen.kt`
- Image capture, EXIF rotation, scaling: `app/src/main/java/com/example/faceit/feature/capture/CaptureScreen.kt`
- ViewModel and result file saving: `app/src/main/java/com/example/faceit/viewmodel/FaceAnalysisViewModel.kt`

**5. Parameters & Defaults**
- Input size: 512×512 (scaling performed in capture).
- Difference threshold (anomaly detection): 20 (hard-coded in `detectAnomalyDifference`).
- Binary threshold default for `threshold()` function: 110.
- Overlay alpha: 120 (in `createOverlay()`).

**6. Results & Interpretation**
- Anomaly score is computed as percentage of white (mask) pixels: score ∈ [0,100].
- In the UI the score is interpreted as:
	- Low: score < 20%
	- Medium: 20% ≤ score < 50%
	- High: score ≥ 50%

**7. Reproducibility & How to Run**
- Build with Android Studio or Gradle. Example (project root):

```bash
./gradlew assembleDebug
```

On Windows (PowerShell):

```powershell
gradlew.bat assembleDebug
```

- Open the app, navigate to Capture / Upload, choose or capture an image, then tap "Analyze Face". Processed images and overlay are produced and can be saved via `FaceAnalysisViewModel.saveAllResults()` to `Downloads/FaceIt`.

**8. Limitations**
- The blur named `gaussianBlur()` is implemented as a mean (box) filter; it is not a true Gaussian kernel.
- `morphologyOpening()` currently performs dilation then erosion (closing-like behaviour) — this may not remove small foreground noise as intended. If classical opening is desired, change the order to erosion then dilation.
- All operations use direct `Bitmap.getPixel`/`setPixel` loops in Kotlin which may be slow for larger images or on lower-end devices.
- Thresholds and heuristics are fixed constants and may not generalize across cameras, lighting, or skin tones.

**9. Recommendations & Next Steps**
- Replace the mean blur with a separable Gaussian (3×3 or 5×5) for better smoothing with similar cost.
- Fix `morphologyOpening()` order if classical opening is intended.
- Expose thresholds (difference and binary) in the UI for interactive tuning and/or add automatic/adaptive thresholding (Otsu or local/adaptive threshold).
- Accelerate heavy pixel operations using RenderScript (deprecated), JNI+NDK, or an optimized library such as OpenCV.
- Add evaluation scripts and a small labelled image set to measure precision/recall of anomaly detection and tune parameters.

**10. Appendix — Quick file map**
- `app/src/main/java/com/example/faceit/helper/ImageProcessor.kt` — image-processing functions used by the app.
- `app/src/main/java/com/example/faceit/feature/processing/ProcessingScreen.kt` — runs the pipeline on `Dispatchers.Default` coroutine.
- `app/src/main/java/com/example/faceit/feature/capture/CaptureScreen.kt` — camera/gallery input, EXIF rotation, scaling to 512×512.
- `app/src/main/java/com/example/faceit/viewmodel/FaceAnalysisViewModel.kt` — stores bitmaps, saves PNG outputs to `Downloads/FaceIt`.

If you want, I can produce:
- a short evaluation harness that runs the pipeline on a folder of images and writes scores, or
- implement one of the recommended improvements (fix morphology order, expose thresholds, or replace blur with separable Gaussian/OpenCV).
Indicate which option you prefer and I will proceed.
