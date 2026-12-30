package com.example.playboxrental.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.ui.components.BottomNavigationBar
import com.example.playboxrental.util.formatRupiah

@Composable
fun PackageScreen(
    packages: List<PackageItem> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRetry: () -> Unit = {},
    onPackageClick: (Int) -> Unit = {},
    onNavigateBottom: (String) -> Unit = {}
) {
    val consoleFilters = remember(packages) {
        listOf("Semua") + packages.map { it.namaPs }.distinct()
    }
    var selectedFilter by remember { mutableStateOf("Semua") }

    val filteredPackages = remember(packages, selectedFilter) {
        if (selectedFilter == "Semua") {
            packages
        } else {
            packages.filter { it.namaPs.equals(selectedFilter, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
            .statusBarsPadding()
    ) {

        // HEADER PAKET
        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    color = Color(0xFF10254A),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(
                    horizontal = 24.dp,
                    vertical = 24.dp
                )
        ) {
            Text(
                text = "Pilih Paket Rental",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Temukan paket PlayStation yang sesuai untukmu.",
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Color(0xFFD5E0F2)
            )
        }

        // Filter konsol bila data tersedia
        if (consoleFilters.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                consoleFilters.forEach { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2874D0),
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color(0xFF10254A)
                        )
                    )
                }
            }
        }

        // KONTEN DAFTAR PAKET
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when {
                isLoading && packages.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = Color(0xFF2874D0))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Memuat paket rental...",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }

                !errorMessage.isNullOrBlank() && packages.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = errorMessage,
                            color = Color.Gray,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2874D0)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Muat Ulang", color = Color.White)
                        }
                    }
                }

                filteredPackages.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada paket rental tersedia.",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(onClick = onRetry) {
                            Text("Muat Ulang", color = Color(0xFF2874D0))
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(filteredPackages, key = { it.idPackage }) { paket ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = paket.namaPaket,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10254A),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            color = Color(0xFFEAF1FC),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = paket.namaPs,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF2874D0),
                                                modifier = Modifier.padding(
                                                    horizontal = 8.dp,
                                                    vertical = 4.dp
                                                )
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = paket.deskripsi?.takeIf { it.isNotBlank() }
                                            ?: "Paket rental ${paket.namaPs}",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Durasi",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )

                                            Text(
                                                text = "${paket.durasiJam} Jam",
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF10254A)
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                text = "Harga",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )

                                            Text(
                                                text = formatRupiah(paket.harga),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2874D0)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            onPackageClick(paket.idPackage)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2874D0),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "Lihat Detail Paket",
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        BottomNavigationBar(
            currentRoute = "package",
            onNavigate = onNavigateBottom
        )
    }
}
