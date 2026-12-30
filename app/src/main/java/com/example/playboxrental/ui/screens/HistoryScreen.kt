package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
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
    LaunchedEffect(Unit) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    Color(0xFF10254A),
                    RoundedCornerShape(24.dp)
                )
                .padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Riwayat Pesanan",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Pantau status penyewaan PlayStation kamu.",
                        fontSize = 13.sp,
                        color = Color(0xFFD5E0F2)
                    )
                }

                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang",
                        tint = Color.White
                    )
                }
            }
        }

        // KONTEN RIWAYAT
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
                        CircularProgressIndicator(color = Color(0xFF2874D0))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Memuat riwayat pesanan...",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }

                !errorMessage.isNullOrBlank() && rentals.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2874D0)
                            ),
                            shape = RoundedCornerShape(12.dp)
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
                        Text(text = "🎮", fontSize = 52.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Belum Ada Pesanan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10254A)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Yuk pilih paket PlayStation favoritmu dan mulai bermain!",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onExplorePackages,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2874D0)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Jelajahi Paket", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
    val (badgeBg, badgeText) = statusBadgeColors(rental.statusPesanan)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pesanan #${rental.idRental}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10254A)
                    )
                    Text(
                        text = formatDisplayDateTime(rental.tanggalPemesanan),
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formatStatusLabel(rental.statusPesanan),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE5EAF2))
            Spacer(modifier = Modifier.height(12.dp))

            rental.detail.forEachIndexed { index, item ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.namaPaket,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10254A)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.namaPs} • Unit: ${item.kodeUnit} • ${item.durasiJam} Jam",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${formatDisplayDateTime(item.tanggalMulaiSewa)} — ${formatDisplayDateTime(item.tanggalSelesaiSewa)}",
                        fontSize = 12.sp,
                        color = Color(0xFF334155)
                    )
                }
                if (index < rental.detail.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFE5EAF2))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Pengiriman",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = formatStatusLabel(rental.statusPengiriman),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF10254A)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Harga",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = formatRupiah(rental.totalHarga),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2874D0)
                    )
                }
            }
        }
    }
}

private fun statusBadgeColors(status: String): Pair<Color, Color> {
    return when (status.lowercase()) {
        "menunggu_konfirmasi" -> Color(0xFFFEF3C7) to Color(0xFF92400E)
        "menunggu_pembayaran" -> Color(0xFFFFEDD5) to Color(0xFF9A3412)
        "diproses" -> Color(0xFFE0F2FE) to Color(0xFF075985)
        "berlangsung" -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
        "selesai" -> Color(0xFFDCFCE7) to Color(0xFF166534)
        "dibatalkan" -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
        else -> Color(0xFFEAF1FC) to Color(0xFF10254A)
    }
}
