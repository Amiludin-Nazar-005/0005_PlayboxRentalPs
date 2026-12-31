package com.example.playboxrental.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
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
import com.example.playboxrental.ui.components.GameThumbnail
import com.example.playboxrental.util.formatRupiah
import com.example.playboxrental.util.formatStatusLabel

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
    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val bg = Color(0xFFF6F8FB)
    val border = Color(0xFFE6ECF3)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)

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
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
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
                Surface(
                    onClick = onBackClick,
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 22.sp, color = textPrimary, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Detail Paket",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Text(
                        text = namaPs,
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                }
            }
            HorizontalDivider(color = border, thickness = 1.dp)
        }

        // Scrollable detail content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Main Package Info Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = nama,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = Color(0xFFEEF4FC),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = namaPs.replace("PlayStation ", "PS"),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF123B83),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = deskripsi,
                        fontSize = 13.sp,
                        color = textSecondary,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFFEDF1F7))
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Durasi Rental", fontSize = 11.sp, color = textSecondary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(durasiText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = textPrimary)
                        }
                        if (!packageItem?.jenisLayanan.isNullOrBlank()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Layanan", fontSize = 11.sp, color = textSecondary)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formatStatusLabel(packageItem.jenisLayanan),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Facilities Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Fasilitas Paket",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    fasilitas.forEach { item ->
                        Row(
                            modifier = Modifier.padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = item, fontSize = 13.sp, color = Color(0xFF334155))
                        }
                    }
                }
            }

            // Games Card
            if (isLoadingGames || games.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, border)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Daftar Game Tersedia",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        if (isLoadingGames && games.isEmpty()) {
                            CircularProgressIndicator(
                                color = accentBlue,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            games.forEachIndexed { idx, game ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GameThumbnail(
                                        imageUrl = game.foto,
                                        contentDescription = game.namaGame,
                                        size = 44.dp,
                                        cornerRadius = 10.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = game.namaGame,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textPrimary
                                        )
                                        if (!game.deskripsi.isNullOrBlank()) {
                                            Text(
                                                text = game.deskripsi,
                                                fontSize = 11.sp,
                                                color = textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (!game.genre.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            color = bg,
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, border)
                                        ) {
                                            Text(
                                                text = game.genre,
                                                fontSize = 10.sp,
                                                color = textSecondary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                if (idx < games.lastIndex) {
                                    HorizontalDivider(color = Color(0xFFEDF1F7))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky bottom price + CTA bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
        ) {
            HorizontalDivider(color = border, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Harga Paket", fontSize = 11.sp, color = textSecondary)
                    Text(
                        text = hargaText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentBlue
                    )
                }
                Button(
                    onClick = onContinueClick,
                    enabled = packageItem != null,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = navy800,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = "Pesan Sekarang",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
