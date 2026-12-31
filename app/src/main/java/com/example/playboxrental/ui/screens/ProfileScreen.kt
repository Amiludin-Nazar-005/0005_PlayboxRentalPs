package com.example.playboxrental.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.UserData
import com.example.playboxrental.ui.components.BottomNavigationBar

@Composable
fun ProfileScreen(
    user: UserData? = null,
    isLoading: Boolean = false,
    onLoadProfile: () -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToPackages: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onNavigateBottom: (String) -> Unit = {}
) {
    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val bg = Color(0xFFF6F8FB)
    val border = Color(0xFFE6ECF3)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)
    val dangerRed = Color(0xFFDC2626)

    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onLoadProfile()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Keluar dari akun?", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            },
            text = {
                Text("Apakah kamu yakin ingin keluar dari akun Patachi?", fontSize = 13.sp, color = textSecondary)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = dangerRed),
                    shape = RoundedCornerShape(10.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("Keluar", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = textSecondary)
                }
            }
        )
    }

    val initials = user?.nama
        ?.trim()
        ?.split(" ")
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercase() }
        ?.ifBlank { "P" }
        ?: "P"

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
                    Text("Profil", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("Informasi akun Patachi kamu", fontSize = 12.sp, color = textSecondary)
                }
            }
            HorizontalDivider(color = border, thickness = 1.dp)
        }

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = accentBlue,
                trackColor = Color(0xFFEEF4FC)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar header card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(navy800, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.nama?.ifBlank { "Pengguna Patachi" } ?: "Pengguna Patachi",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = textPrimary
                        )
                        Text(user?.email.orEmpty(), fontSize = 12.sp, color = textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = Color(0xFFEEF4FC),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = (user?.role ?: "pelanggan").replaceFirstChar { it.uppercase() },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF123B83),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            // Account details card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileInfoRow(Icons.Outlined.Person, "Nama Lengkap", user?.nama?.ifBlank { "-" } ?: "-")
                    HorizontalDivider(color = Color(0xFFEDF1F7), modifier = Modifier.padding(vertical = 12.dp))
                    ProfileInfoRow(Icons.Outlined.Email, "Email", user?.email?.ifBlank { "-" } ?: "-")
                    HorizontalDivider(color = Color(0xFFEDF1F7), modifier = Modifier.padding(vertical = 12.dp))
                    ProfileInfoRow(Icons.Outlined.Phone, "Nomor Telepon", user?.noTelepon?.ifBlank { "Belum diisi" } ?: "Belum diisi")
                }
            }

            // Quick menu card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column {
                    ProfileMenuItem(
                        icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                        title = "Riwayat Pesanan",
                        subtitle = "Lihat status dan daftar sewa kamu",
                        onClick = onNavigateToHistory
                    )
                    HorizontalDivider(color = Color(0xFFEDF1F7), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuItem(
                        icon = Icons.Outlined.SportsEsports,
                        title = "Jelajahi Paket Rental",
                        subtitle = "Pilihan konsol & harga terbaru",
                        onClick = onNavigateToPackages
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Logout button
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = dangerRed),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Keluar",
                    tint = dangerRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        BottomNavigationBar(
            currentRoute = "profile",
            onNavigate = onNavigateBottom
        )
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 11.sp, color = Color(0xFF64748B))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(Color(0xFFEEF4FC), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, title, tint = Color(0xFF123B83), modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF64748B))
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
    }
}
