package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.ui.components.BottomNavigationBar
import com.example.playboxrental.util.formatRupiah

private val Navy = Color(0xFF061638)
private val Blue = Color(0xFF123B83)
private val LightBlue = Color(0xFF2874D0)
private val Background = Color(0xFFF5F7FC)

@Composable
fun HomeScreen(
    userName: String = "",
    consoles: List<ConsoleItem> = emptyList(),
    packages: List<PackageItem> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onExplorePackages: () -> Unit = {},
    onConsoleClick: (ConsoleItem) -> Unit = {},
    onNavigateBottom: (String) -> Unit = {}
) {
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
                text = if (userName.isNotBlank()) "Halo, $userName! 👋" else "Halo, Selamat Datang! 👋",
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
                    modifier = Modifier.clickable {
                        onExplorePackages()
                    },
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

            // Daftar paket / konsol dari API
            Text(
                text = "Pilihan Konsol & Paket Sewa",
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

            if (isLoading && consoles.isEmpty() && packages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LightBlue)
                }
            } else if (!errorMessage.isNullOrBlank() && consoles.isEmpty() && packages.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = onRetry) {
                            Text("Coba Lagi", color = LightBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else if (consoles.isNotEmpty()) {
                consoles.forEachIndexed { index, console ->
                    val minPrice = packages
                        .filter { it.namaPs.equals(console.namaPs, ignoreCase = true) }
                        .minOfOrNull { it.harga }

                    val cardColor = if (index % 2 == 0) Blue else LightBlue

                    PackageHomeCard(
                        title = console.namaPs,
                        description = console.deskripsi
                            ?.takeIf { it.isNotBlank() }
                            ?: "Lihat paket dan daftar game untuk ${console.namaPs}.",
                        price = if (minPrice != null) {
                            "Mulai ${formatRupiah(minPrice)}"
                        } else {
                            "Lihat Paket"
                        },
                        color = cardColor,
                        onClick = { onConsoleClick(console) }
                    )

                    if (index < consoles.lastIndex) {
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }
            } else {
                // Fallback tampilan awal saat belum ada data dari server
                PackageHomeCard(
                    title = "PlayStation 4",
                    description = "Pilihan seru untuk bermain bersama.",
                    price = "Mulai Rp50.000",
                    color = Blue,
                    onClick = onExplorePackages
                )

                Spacer(modifier = Modifier.height(14.dp))

                PackageHomeCard(
                    title = "PlayStation 5",
                    description = "Nikmati pengalaman gaming generasi baru.",
                    price = "Mulai Rp70.000",
                    color = LightBlue,
                    onClick = onExplorePackages
                )
            }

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
        BottomNavigationBar(
            currentRoute = "home",
            onNavigate = onNavigateBottom
        )
    }
}

@Composable
fun PackageHomeCard(
    title: String,
    description: String,
    price: String,
    color: Color,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = price,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )
                Text(
                    text = "Lihat Paket →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = color
                )
            }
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
