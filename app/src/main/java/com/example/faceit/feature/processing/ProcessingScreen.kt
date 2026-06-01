package com.example.faceit.feature.processing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import com.example.faceit.viewmodel.FaceAnalysisViewModel
import com.example.faceit.helper.ImageProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ProcessingScreen(
    viewModel: FaceAnalysisViewModel,
    onProcessingFinished: () -> Unit
) {

    val progress = remember {
        mutableFloatStateOf(0f)
    }

    val percentage = remember {
        mutableIntStateOf(0)
    }

    val primaryBlue = Color(0xFF2962FF)

    LaunchedEffect(Unit) {
        val originalBitmap =
            viewModel.originalBitmap.value

        if (originalBitmap != null) {

            withContext(Dispatchers.Default) {

                val grayscaleBitmap =
                    ImageProcessor.toGrayscale(
                        originalBitmap
                    )

                viewModel.grayscaleBitmap.value =
                    grayscaleBitmap

                val blurBitmap =
                    ImageProcessor.gaussianBlur(
                        grayscaleBitmap
                    )

                viewModel.blurBitmap.value =
                    blurBitmap

                val rawThresholdBitmap =
                    ImageProcessor.detectAnomalyDifference(
                        grayscaleBitmap,
                        blurBitmap
                    )

                val thresholdBitmap =
                    ImageProcessor.morphologyOpening(
                        rawThresholdBitmap
                    )

                viewModel.thresholdBitmap.value =
                    thresholdBitmap

                val anomalyScore =
                    ImageProcessor.calculateAnomalyScore(
                        thresholdBitmap
                    )

                viewModel.anomalyScore.floatValue =
                    anomalyScore

                val overlayBitmap =
                    ImageProcessor.createOverlay(
                        originalBitmap,
                        thresholdBitmap
                    )

                viewModel.overlayBitmap.value =
                    overlayBitmap
            }
        }

        for (i in 1..100) {

            delay(35)

            progress.floatValue = i / 100f
            percentage.intValue = i
        }

        delay(500)

        onProcessingFinished()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        CircularProgressIndicator(
            progress = {
                progress.floatValue
            },

            modifier = Modifier.size(180.dp),

            strokeWidth = 10.dp,

            color = primaryBlue
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "${percentage.intValue}%",

            fontSize = 42.sp,

            fontWeight = FontWeight.Bold,

            color = primaryBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Processing image...",

            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(42.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(24.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF7F8FC)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Processing Stages",

                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(text = "• Enhancing image")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Filtering")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Segmentation")
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "• Analyzing anomalies")
            }
        }
    }
}