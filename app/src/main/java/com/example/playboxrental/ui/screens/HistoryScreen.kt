package com.example.playboxrental.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.RentalData
import com.example.playboxrental.ui.components.BottomNavigationBar
import com.example.playboxrental.util.formatDisplayDateTime
import com.example.playboxrental.util.formatRupiah
import com.example.playboxrental.util.formatStatusLabel

@Composable
fun HistoryScreen(
    rentals: List<RentalData> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onExplorePackages: () -> Unit = {},
    onNavigateBottom: (String) -> Unit = {}
) {
    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val bg = Color(0xFFF6F8FB)
    val border = Color(0xFFE6ECF3)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)

    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
    ) {
        // Minimal top bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Riwayat Pesanan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = "${rentals.size} pesanan tercatat",
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
                Surface(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Muat ulang",
                            tint = textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = border, thickness = 1.dp)
        }

        // Content
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                isLoading && rentals.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = accentBlue, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Memuat riwayat pesanan...", fontSize = 13.sp, color = textSecondary)
                    }
                }

                !errorMessage.isNullOrBlank() && rentals.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(errorMessage, fontSize = 13.sp, color = textSecondary, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = navy800),
                            shape = RoundedCornerShape(10.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Text("Coba Lagi", color = Color.White)
                        }
                    }
                }

                rentals.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFFEEF4FC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFF123B83),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Belum Ada Pesanan", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pilih paket PlayStation favoritmu untuk mulai menyewa.",
                            fontSize = 13.sp,
                            color = textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onExplorePackages,
                            colors = ButtonDefaults.buttonColors(containerColor = navy800),
                            shape = RoundedCornerShape(10.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Text("Jelajahi Paket", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rentals, key = { it.idRental }) { rental ->
                            RentalHistoryCard(rental = rental)
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            currentRoute = "history",
            onNavigate = onNavigateBottom
        )
    }
}

@Composable
private fun RentalHistoryCard(rental: RentalData) {
    val (badgeText, badgeBg) = historyBadgeColors(rental.statusPesanan)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE6ECF3))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pesanan #${rental.idRental}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = formatDisplayDateTime(rental.tanggalPemesanan),
                        fontSize = 11.sp,
                        color = textSecondary
                    )
                }

                Surface(color = badgeBg, shape = RoundedCornerShape(999.dp)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(modifier = Modifier.size(6.dp).background(badgeText, CircleShape))
                        Text(
                            text = formatStatusLabel(rental.statusPesanan),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEDF1F7))
            Spacer(modifier = Modifier.height(10.dp))

            rental.detail.forEachIndexed { index, item ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${item.namaPaket} · ${item.kodeUnit}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, null, tint = textSecondary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${formatDisplayDateTime(item.tanggalMulaiSewa)} (${item.durasiJam} jam)",
                            fontSize = 12.sp,
                            color = textSecondary
                        )
                    }
                }
                if (index < rental.detail.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFEDF1F7))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocalShipping, null, tint = Color(0xFF123B83), modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatStatusLabel(rental.statusPengiriman),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF123B83)
                    )
                }

                Text(
                    text = formatRupiah(rental.totalHarga),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2874D0)
                )
            }
        }
    }
}

private fun historyBadgeColors(status: String): Pair<Color, Color> {
    return when (status.lowercase()) {
        "menunggu_konfirmasi" -> Color(0xFFB45309) to Color(0xFFFEF3C7)
        "menunggu_pembayaran" -> Color(0xFFC2410C) to Color(0xFFFFEDD5)
        "diproses" -> Color(0xFF0369A1) to Color(0xFFE0F2FE)
        "berlangsung" -> Color(0xFF1D4ED8) to Color(0xFFDBEAFE)
        "selesai" -> Color(0xFF15803D) to Color(0xFFECFDF5)
        "ditolak", "dibatalkan" -> Color(0xFFDC2626) to Color(0xFFFEF2F2)
        else -> Color(0xFF123B83) to Color(0xFFEEF4FC)
    }
}
