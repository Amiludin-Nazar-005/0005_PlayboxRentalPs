package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.ui.theme.PlayboxRentalTheme

@Composable
fun SplashScreen() {
    val navyDark = Color(0xFF061638)
    val navyBlue = Color(0xFF123B83)
    val lightBlue = Color(0xFF2874D0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        navyDark,
                        navyBlue,
                        lightBlue,
                        navyDark
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {

        // Dekorasi lingkaran latar belakang
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = 150.dp, y = (-280).dp)
                .background(
                    Color.White.copy(alpha = 0.04f),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(230.dp)
                .offset(x = (-150).dp, y = 280.dp)
                .background(
                    Color.White.copy(alpha = 0.05f),
                    CircleShape
                )
        )

        // Konten utama
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "🎮",
                fontSize = 76.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Patachi",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Sewa PS, Main Lebih Seru!",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(70.dp))

            Text(
                text = "PLAY • RENT • ENJOY",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp
            )
        }

        // Indikator bagian bawah
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
                .width(70.dp)
                .height(5.dp)
                .background(
                    Color.White.copy(alpha = 0.8f),
                    CircleShape
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    PlayboxRentalTheme {
        SplashScreen()
    }
}