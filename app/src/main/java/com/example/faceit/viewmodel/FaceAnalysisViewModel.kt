package com.example.faceit.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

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

    fun saveAllResults(context: Context) {

        saveBitmap(
            context,
            originalBitmap.value,
            "original.png"
        )

        saveBitmap(
            context,
            grayscaleBitmap.value,
            "grayscale.png"
        )

        saveBitmap(
            context,
            blurBitmap.value,
            "gaussian_blur.png"
        )

        saveBitmap(
            context,
            thresholdBitmap.value,
            "threshold.png"
        )

        saveBitmap(
            context,
            overlayBitmap.value,
            "overlay.png"
        )
    }

    private fun saveBitmap(
        context: Context,
        bitmap: Bitmap?,
        fileName: String
    ) {

        if (bitmap == null) return

        val values = ContentValues().apply {

            put(
                MediaStore.MediaColumns.DISPLAY_NAME,
                fileName
            )

            put(
                MediaStore.MediaColumns.MIME_TYPE,
                "image/png"
            )

            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/FaceIt"
            )
        }

        val uri = context.contentResolver.insert(
            MediaStore.Downloads.EXTERNAL_CONTENT_URI,
            values
        ) ?: return

        context.contentResolver
            .openOutputStream(uri)
            ?.use { outputStream ->

                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    outputStream
                )
            }
    }
}