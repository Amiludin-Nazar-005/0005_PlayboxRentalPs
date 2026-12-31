package com.example.playboxrental.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.R
import com.example.playboxrental.ui.theme.PlayboxRentalTheme

@Composable
fun SplashScreen() {
    val navyDeep = Color(0xFF050E24)
    val navyDark = Color(0xFF091B42)
    val navyBlue = Color(0xFF10347A)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        navyDeep,
                        navyDark,
                        navyBlue,
                        navyDeep
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle radial glow behind logo
        Box(
            modifier = Modifier
                .size(290.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2874D0).copy(alpha = 0.28f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        // Subtle geometric corner accents
        Box(
            modifier = Modifier
                .size(240.dp)
                .offset(x = 150.dp, y = (-300).dp)
                .background(Color.White.copy(alpha = 0.03f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(210.dp)
                .offset(x = (-150).dp, y = 300.dp)
                .background(Color(0xFF38BDF8).copy(alpha = 0.04f), CircleShape)
        )

        // Main brand content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_patachi),
                contentDescription = "Logo Patachi",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(210.dp)
                    .height(136.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Patachi",
                color = Color.White,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sewa PlayStation, Main Lebih Seru",
                color = Color(0xFFCBD5E1),
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center
            )
        }

        // Bottom tagline
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PLAY  •  RENT  •  ENJOY",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.65f), CircleShape)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    PlayboxRentalTheme {
        SplashScreen()
    }
}
