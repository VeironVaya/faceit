package com.example.faceit.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

@Composable
fun HomeScreen(
    onTakePhotoClick: () -> Unit
) {

    val primaryBlue = Color(0xFF2962FF)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // Top Bar
        RowSection()

        Spacer(modifier = Modifier.height(32.dp))

        // Title
        Text(
            text = "FaceIt",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = primaryBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Facial Skin Anomaly Analysis",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Using Digital Image Processing",
            fontSize = 18.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(40.dp))

        // Face Illustration Placeholder
        Card(
            modifier = Modifier.size(180.dp),

            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF5F7FF)
            ),

            shape = RoundedCornerShape(24.dp)
        ) {

            Column(
                modifier = Modifier.fillMaxSize(),

                verticalArrangement = Arrangement.Center,

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = primaryBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Face Preview",
                    color = primaryBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Take Photo Button
        Button(
            onClick = onTakePhotoClick,

            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp),

            colors = ButtonDefaults.buttonColors(
                containerColor = primaryBlue
            )
        ) {

            Icon(
                imageVector = Icons.Outlined.CameraAlt,
                contentDescription = null
            )

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "Take Photo",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Upload Button
        OutlinedButton(
            onClick = onTakePhotoClick,

            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),

            shape = RoundedCornerShape(18.dp)
        ) {

            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = null
            )

            Spacer(modifier = Modifier.size(8.dp))

            Text(
                text = "Upload from Gallery",
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Tips Card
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

                Icon(
                    imageVector = Icons.Outlined.WbSunny,
                    contentDescription = null,
                    tint = primaryBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Photo Tips",
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text =
                    "Use good lighting, face the camera directly, and avoid excessive makeup for better analysis results.",

                    color = Color.Gray,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun RowSection() {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {

        IconButton(
            onClick = {

            }
        ) {

            Icon(
                imageVector = Icons.Outlined.Menu,
                contentDescription = null
            )
        }
    }
}