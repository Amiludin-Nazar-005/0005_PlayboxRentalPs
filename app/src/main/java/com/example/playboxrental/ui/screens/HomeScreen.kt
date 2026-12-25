
package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF061638)
private val Blue = Color(0xFF123B83)
private val LightBlue = Color(0xFF2874D0)
private val Background = Color(0xFFF5F7FC)

@Composable
fun HomeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            // Header
            Text(
                text = "Patachi 🎮",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Halo, Selamat Datang! 👋",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Mau main apa hari ini?",
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Banner utama
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Blue, RoundedCornerShape(22.dp))
                    .padding(22.dp)
            ) {
                Text(
                    text = "PLAYBOX RENTAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBBD7FF)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Main Seru,\nTanpa Ribet!",
                    fontSize = 25.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(9.dp))

                Text(
                    text = "Pilih konsol favoritmu dan nikmati pengalaman bermain yang menyenangkan.",
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    Text(
                        text = "Jelajahi Paket  →",
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 11.dp
                        ),
                        color = Blue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Daftar paket
            Text(
                text = "Pilihan Paket Sewa",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Temukan konsol yang cocok untukmu.",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            PackageHomeCard(
                title = "PlayStation 4",
                description = "Pilihan seru untuk bermain bersama.",
                price = "Mulai Rp50.000",
                color = Blue
            )

            Spacer(modifier = Modifier.height(14.dp))

            PackageHomeCard(
                title = "PlayStation 5",
                description = "Nikmati pengalaman gaming generasi baru.",
                price = "Mulai Rp70.000",
                color = LightBlue
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Keunggulan
            Text(
                text = "Kenapa Pilih Patachi?",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Spacer(modifier = Modifier.height(14.dp))

            FeatureItem("Pilihan konsol beragam")
            FeatureItem("Paket sewa fleksibel")
            FeatureItem("Layanan antar dan jemput")

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Navigasi bawah
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem("⌂", "Home", true)
            BottomItem("▤", "Pesanan", false)
            BottomItem("♙", "Profil", false)
        }
    }
}

@Composable
fun PackageHomeCard(
    title: String,
    description: String,
    price: String,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = price,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
        }
    }
}

@Composable
fun FeatureItem(text: String) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "✓",
            color = LightBlue,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            fontSize = 13.sp,
            color = Color.DarkGray
        )
    }
}

@Composable
fun BottomItem(
    icon: String,
    label: String,
    selected: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 20.sp,
            color = if (selected) Blue else Color.Gray
        )

        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) Blue else Color.Gray
        )
    }
}
