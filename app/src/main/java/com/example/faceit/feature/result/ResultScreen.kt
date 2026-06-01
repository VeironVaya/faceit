package com.example.faceit.feature.result

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.faceit.viewmodel.FaceAnalysisViewModel

@Composable
fun ResultScreen(
    viewModel: FaceAnalysisViewModel,
    onViewProcessingClick: () -> Unit,
    onDownloadClick: () -> Unit
) {

    val primaryBlue = Color(0xFF2962FF)

    val score = viewModel.anomalyScore.floatValue

    val anomalyLevel =
        when {

            score < 20f -> "Low"

            score < 50f -> "Medium"

            else -> "High"
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        // Result Card
        Card(
            modifier = Modifier.fillMaxWidth(),

            shape = RoundedCornerShape(28.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF7F8FC)
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Anomaly Score",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "${String.format("%.1f", viewModel.anomalyScore.floatValue)}%",
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF4A4A)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Level: $anomalyLevel",
                    fontSize = 18.sp,
                    color = Color(0xFFFF9800)
                )

                Spacer(modifier = Modifier.height(28.dp))

                LinearProgressIndicator(
                    progress = {
                        score / 100f
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),

                    color =
                    when {

                        score < 20f -> Color(0xFF4CAF50)

                        score < 50f -> Color(0xFFFF9800)

                        else -> Color(0xFFF44336)
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text =
                    when {

                        score < 20f ->
                            "Very few anomaly areas detected."

                        score < 50f ->
                            "Detected several facial skin anomaly areas."

                        else ->
                            "Detected many facial skin anomaly areas."
                    },

                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // View Processing Button
        Button(
            onClick = onViewProcessingClick,

            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = primaryBlue
            )
        ) {

            Text(
                text = "View Processing Results",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Download Button
        OutlinedButton(
            onClick = onDownloadClick,

            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp)
        ) {

            Text(
                text = "Download Results",
                fontSize = 16.sp
            )
        }
    }
}