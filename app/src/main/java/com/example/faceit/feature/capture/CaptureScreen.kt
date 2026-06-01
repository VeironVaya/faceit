package com.example.faceit.feature.capture

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import com.example.faceit.viewmodel.FaceAnalysisViewModel
import android.graphics.BitmapFactory
import androidx.core.net.toFile
import android.graphics.Bitmap
import java.io.InputStream
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface

@Composable
fun CaptureScreen(
    viewModel: FaceAnalysisViewModel,
    onBackClick: () -> Unit,
    onAnalyzeClick: () -> Unit
) {

    val primaryBlue = Color(0xFF2962FF)

    val context = LocalContext.current

    val selectedImageUri = remember {
        mutableStateOf<Uri?>(null)
    }

    val cameraImageUri = remember {
        createImageUri(context)
    }

    // Gallery Picker
    val galleryLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->

            selectedImageUri.value = uri

            if (uri != null) {

                val inputStream =
                    context.contentResolver.openInputStream(uri)

                val originalBitmap =
                    BitmapFactory.decodeStream(inputStream)

                var bitmap =
                    Bitmap.createScaledBitmap(
                        originalBitmap,
                        512,
                        512,
                        true
                    )

                val rotationStream =
                    context.contentResolver.openInputStream(uri)

                if (rotationStream != null) {

                    bitmap = rotateBitmapIfRequired(
                        bitmap,
                        rotationStream
                    )
                }

                viewModel.originalBitmap.value = bitmap
            }
        }

    // Full Resolution Camera Capture
    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->

            if (success) {

                selectedImageUri.value = cameraImageUri

                val inputStream =
                    context.contentResolver.openInputStream(cameraImageUri)

                val originalBitmap =
                    BitmapFactory.decodeStream(inputStream)

                var bitmap =
                    Bitmap.createScaledBitmap(
                        originalBitmap,
                        512,
                        512,
                        true
                    )

                val rotationStream =
                    context.contentResolver.openInputStream(cameraImageUri)

                if (rotationStream != null) {

                    bitmap = rotateBitmapIfRequired(
                        bitmap,
                        rotationStream
                    )
                }

                viewModel.originalBitmap.value = bitmap
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {

        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBackClick
            ) {

                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = null
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Capture / Upload",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Preview Area
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            shape = RoundedCornerShape(28.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF4F4F4)
            )
        ) {

            if (selectedImageUri.value != null) {

                AsyncImage(
                    model = selectedImageUri.value,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

            } else {

                Column(
                    modifier = Modifier.fillMaxSize(),

                    horizontalAlignment = Alignment.CenterHorizontally,

                    verticalArrangement = Arrangement.Center
                ) {

                    Icon(
                        imageVector = Icons.Outlined.Image,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "No image selected",
                        color = Color.Gray,
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text =
            "Ensure your face is inside the frame and lighting is sufficient.",

            fontSize = 15.sp,
            color = Color.Gray,
            lineHeight = 24.sp,

            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Bottom Controls
        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceEvenly,

            verticalAlignment = Alignment.CenterVertically
        ) {

            // Gallery Button
            IconButton(
                onClick = {
                    galleryLauncher.launch("image/*")
                },

                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF3F4F8))
            ) {

                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = null,
                    tint = Color.Black
                )
            }

            // Capture Button
            Card(
                onClick = {
                    cameraLauncher.launch(cameraImageUri)
                },

                modifier = Modifier.size(88.dp),

                shape = CircleShape,

                colors = CardDefaults.cardColors(
                    containerColor = primaryBlue
                )
            ) {

                Column(
                    modifier = Modifier.fillMaxSize(),

                    horizontalAlignment = Alignment.CenterHorizontally,

                    verticalArrangement = Arrangement.Center
                ) {

                    Card(
                        modifier = Modifier.size(72.dp),

                        shape = CircleShape,

                        colors = CardDefaults.cardColors(
                            containerColor = primaryBlue
                        ),

                        border = BorderStroke(
                            4.dp,
                            Color.White
                        )
                    ) {

                    }
                }
            }

            // Camera Icon Button
            IconButton(
                onClick = {
                    cameraLauncher.launch(cameraImageUri)
                },

                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF3F4F8))
            ) {

                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        androidx.compose.material3.Button(
            onClick = onAnalyzeClick,

            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = primaryBlue
            )
        ) {

            Text(
                text = "Analyze Face",
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun rotateBitmapIfRequired(
    bitmap: Bitmap,
    inputStream: InputStream
): Bitmap {

    val exif = ExifInterface(inputStream)

    val orientation = exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL
    )

    val matrix = Matrix()

    when (orientation) {

        ExifInterface.ORIENTATION_ROTATE_90 -> {
            matrix.postRotate(90f)
        }

        ExifInterface.ORIENTATION_ROTATE_180 -> {
            matrix.postRotate(180f)
        }

        ExifInterface.ORIENTATION_ROTATE_270 -> {
            matrix.postRotate(270f)
        }

        else -> {
            return bitmap
        }
    }

    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true
    )
}

fun createImageUri(context: Context): Uri {

    val image = File(
        context.cacheDir,
        "camera_photo_${System.currentTimeMillis()}.jpg"
    )

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        image
    )
}