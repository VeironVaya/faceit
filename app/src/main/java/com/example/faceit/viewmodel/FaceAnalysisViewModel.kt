package com.example.faceit.viewmodel
import androidx.compose.runtime.mutableFloatStateOf
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import android.os.Environment
import java.io.File
import java.io.FileOutputStream

class FaceAnalysisViewModel : ViewModel() {

    // Original image
    val originalBitmap = mutableStateOf<Bitmap?>(null)

    // Processed images
    val grayscaleBitmap = mutableStateOf<Bitmap?>(null)

    val blurBitmap = mutableStateOf<Bitmap?>(null)

    val thresholdBitmap = mutableStateOf<Bitmap?>(null)

    val overlayBitmap = mutableStateOf<Bitmap?>(null)

    // Analysis result
    val anomalyScore = mutableFloatStateOf(0f)

    fun saveAllResults() {

        val folder =
            File(
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS
                ),
                "FaceIt"
            )

        if (!folder.exists()) {
            folder.mkdirs()
        }

        saveBitmap(
            originalBitmap.value,
            File(folder, "original.png")
        )

        saveBitmap(
            grayscaleBitmap.value,
            File(folder, "grayscale.png")
        )

        saveBitmap(
            blurBitmap.value,
            File(folder, "gaussian_blur.png")
        )

        saveBitmap(
            thresholdBitmap.value,
            File(folder, "threshold.png")
        )

        saveBitmap(
            overlayBitmap.value,
            File(folder, "overlay.png")
        )
    }

    private fun saveBitmap(
        bitmap: Bitmap?,
        file: File
    ) {

        if (bitmap == null) return

        val outputStream =
            FileOutputStream(file)

        bitmap.compress(
            Bitmap.CompressFormat.PNG,
            100,
            outputStream
        )

        outputStream.flush()
        outputStream.close()
    }
}