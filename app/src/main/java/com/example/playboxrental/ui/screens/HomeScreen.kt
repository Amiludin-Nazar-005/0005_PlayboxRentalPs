package com.example.playboxrental.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.R
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.ui.components.BottomNavigationBar
import com.example.playboxrental.util.formatRupiah

private val HomeNavy = Color(0xFF10254A)
private val HomeBlue = Color(0xFF123B83)
private val HomeAccent = Color(0xFF2874D0)
private val HomeBg = Color(0xFFF6F8FB)
private val HomeSoftBlue = Color(0xFFEEF4FC)
private val HomeBorder = Color(0xFFE6ECF3)
private val HomeTextPrimary = Color(0xFF0F172A)
private val HomeTextSecondary = Color(0xFF64748B)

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
            .background(HomeBg)
            .statusBarsPadding()
    ) {
        // Minimal clean top bar with Patachi logo
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_patachi),
                        contentDescription = "Logo Patachi",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(42.dp)
                            .height(28.dp)
                    )
                    Column {
                        Text(
                            text = "Patachi",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = HomeNavy
                        )
                        Text(
                            text = if (userName.isNotBlank()) "Halo, $userName" else "Selamat Datang",
                            fontSize = 11.sp,
                            color = HomeTextSecondary
                        )
                    }
                }
            }
            HorizontalDivider(color = HomeBorder, thickness = 1.dp)
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0A1D42), Color(0xFF144291))
                        ),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(22.dp)
            ) {
                // Decorative subtle glow
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 30.dp, y = (-30).dp)
                        .background(Color(0xFF38BDF8).copy(alpha = 0.14f), CircleShape)
                )

                Column {
                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "PLAYBOX RENTAL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBAE6FD),
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Main Seru,\nTanpa Ribet",
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Pilih konsol favoritmu dan kami antar langsung ke tempatmu.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFFCBD5E1)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        onClick = onExplorePackages,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Jelajahi Paket",
                                color = HomeNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = HomeNavy,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pilihan Konsol",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = HomeTextPrimary
                )
                TextButton(
                    onClick = onExplorePackages,
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text(
                        text = "Lihat Semua",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HomeAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when {
                isLoading && consoles.isEmpty() && packages.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HomeAccent, strokeWidth = 2.dp)
                    }
                }

                !errorMessage.isNullOrBlank() && consoles.isEmpty() && packages.isEmpty() -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, HomeBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = errorMessage,
                                fontSize = 13.sp,
                                color = HomeTextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            TextButton(onClick = onRetry) {
                                Text("Coba Lagi", color = HomeAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                consoles.isNotEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        consoles.forEach { console ->
                            val minPrice = packages
                                .filter { it.namaPs.equals(console.namaPs, ignoreCase = true) }
                                .minOfOrNull { it.harga }

                            ConsoleHomeCard(
                                title = console.namaPs,
                                description = console.deskripsi?.takeIf { it.isNotBlank() }
                                    ?: "Tersedia paket reguler & PSBox.",
                                price = if (minPrice != null) "Mulai ${formatRupiah(minPrice)}" else "Lihat Paket",
                                onClick = { onConsoleClick(console) }
                            )
                        }
                    }
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ConsoleHomeCard(
                            title = "PlayStation 4",
                            description = "Pilihan seru untuk bermain bersama.",
                            price = "Mulai Rp50.000",
                            onClick = onExplorePackages
                        )
                        ConsoleHomeCard(
                            title = "PlayStation 5",
                            description = "Nikmati pengalaman gaming generasi baru.",
                            price = "Mulai Rp70.000",
                            onClick = onExplorePackages
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Kenapa Pilih Patachi?",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = HomeTextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, HomeBorder)
            ) {
                Column {
                    FeatureRow(
                        icon = Icons.Outlined.SportsEsports,
                        title = "Pilihan konsol & game lengkap",
                        subtitle = "PS4 dan PS5 dengan koleksi game populer"
                    )
                    HorizontalDivider(color = HomeBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    FeatureRow(
                        icon = Icons.Outlined.Schedule,
                        title = "Paket sewa fleksibel",
                        subtitle = "Durasi sewa sesuai kebutuhan acara kamu"
                    )
                    HorizontalDivider(color = HomeBorder, modifier = Modifier.padding(horizontal = 16.dp))
                    FeatureRow(
                        icon = Icons.Outlined.LocalShipping,
                        title = "Antar & jemput praktis",
                        subtitle = "Langsung dikirim ke lokasi tujuan"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        BottomNavigationBar(
            currentRoute = "home",
            onNavigate = onNavigateBottom
        )
    }
}

@Composable
private fun ConsoleHomeCard(
    title: String,
    description: String,
    price: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, HomeBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(HomeSoftBlue, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.SportsEsports,
                    contentDescription = null,
                    tint = HomeBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = HomeTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = HomeTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = price,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = HomeAccent
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(HomeSoftBlue, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = HomeBlue,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = HomeTextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = HomeTextSecondary
            )
        }
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF15803D),
            modifier = Modifier.size(16.dp)
        )
    }
}
