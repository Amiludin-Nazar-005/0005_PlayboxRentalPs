package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.GameItem
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.util.formatRupiah

@Composable
fun PackageDetailScreen(
    packageItem: PackageItem?,
    consoleId: Int? = null,
    games: List<GameItem> = emptyList(),
    isLoadingGames: Boolean = false,
    onLoadGames: (Int) -> Unit = {},
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {}
) {
    LaunchedEffect(consoleId) {
        if (consoleId != null && consoleId > 0) {
            onLoadGames(consoleId)
        }
    }

    val nama = packageItem?.namaPaket ?: "Paket Rental"
    val deskripsi = packageItem?.deskripsi?.takeIf { it.isNotBlank() }
        ?: "Nikmati pengalaman bermain ${packageItem?.namaPs ?: "PlayStation"} dengan paket pilihan terbaik."
    val durasiText = "${packageItem?.durasiJam ?: 12} Jam"
    val hargaText = if (packageItem != null) formatRupiah(packageItem.harga) else "-"
    val namaPs = packageItem?.namaPs ?: "PlayStation"

    val fasilitas = buildList {
        add("1 Unit $namaPs")
        if (packageItem?.jenisLayanan?.contains("box", ignoreCase = true) == true ||
            nama.contains("PSBox", ignoreCase = true)
        ) {
            add("1 PSBox (Monitor & Box Portable)")
        }
        add("1 Controller")
        add("Kabel HDMI")
        add("Kabel Power")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        // HEADER
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    Color(0xFF10254A),
                    RoundedCornerShape(24.dp)
                )
                .padding(24.dp)
        ) {
            TextButton(
                onClick = onBackClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "← Kembali",
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Detail Paket",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Informasi lengkap paket rental pilihanmu.",
                fontSize = 13.sp,
                color = Color(0xFFD5E0F2)
            )
        }

        // KONTEN DETAIL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = nama,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10254A),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = Color(0xFFEAF1FC),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = namaPs,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2874D0),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = deskripsi,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        lineHeight = 21.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Durasi Rental",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = durasiText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF10254A)
                            )
                        }
                        if (!packageItem?.jenisLayanan.isNullOrBlank()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Layanan",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = packageItem!!.jenisLayanan!!
                                        .replace("_", " ")
                                        .replaceFirstChar { it.uppercase() },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF10254A)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = Color(0xFFE5EAF2))

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Fasilitas Paket",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10254A)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    fasilitas.forEach { item ->
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "✓",
                                color = Color(0xFF2874D0),
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = item,
                                fontSize = 14.sp,
                                color = Color(0xFF334155)
                            )
                        }
                    }

                    // Daftar Game dari backend API
                    if (isLoadingGames || games.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color(0xFFE5EAF2))
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Daftar Game Tersedia",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10254A)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isLoadingGames && games.isEmpty()) {
                            CircularProgressIndicator(
                                color = Color(0xFF2874D0),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            games.forEach { game ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "🎮 ${game.namaGame}",
                                        fontSize = 13.sp,
                                        color = Color(0xFF334155),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!game.genre.isNullOrBlank()) {
                                        Text(
                                            text = game.genre,
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    HorizontalDivider(color = Color(0xFFE5EAF2))

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Harga Paket",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = hargaText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2874D0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onContinueClick,
                enabled = packageItem != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2874D0),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Lanjutkan Pemesanan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
