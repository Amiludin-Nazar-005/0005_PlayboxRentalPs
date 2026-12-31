package com.example.playboxrental.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.AdminGameItem
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.GameRequest
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.data.model.PackageRequest
import com.example.playboxrental.data.model.RentalData
import com.example.playboxrental.data.model.UnitRequest
import com.example.playboxrental.data.model.UserData
import com.example.playboxrental.ui.components.GameThumbnail
import com.example.playboxrental.util.formatDisplayDateTime
import com.example.playboxrental.util.formatRupiah
import com.example.playboxrental.util.formatStatusLabel

// Design tokens khusus Patachi Admin — clean, flat, hairline-bordered
private val Navy900 = Color(0xFF061638)
private val Navy800 = Color(0xFF10254A)
private val BrandBlue = Color(0xFF123B83)
private val AccentBlue = Color(0xFF2874D0)
private val SoftBlueBg = Color(0xFFEEF4FC)
private val SurfaceBg = Color(0xFFF6F8FB)
private val CardBorder = Color(0xFFE6ECF3)
private val DividerColor = Color(0xFFEDF1F7)
private val TextPrimary = Color(0xFF0F172A)
private val TextSecondary = Color(0xFF64748B)
private val DangerRed = Color(0xFFDC2626)
private val DangerBg = Color(0xFFFEF2F2)
private val SuccessGreen = Color(0xFF15803D)
private val SuccessBg = Color(0xFFECFDF5)

private enum class AdminTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    DASHBOARD("Home", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    RENTALS("Pesanan", Icons.AutoMirrored.Filled.ReceiptLong, Icons.AutoMirrored.Outlined.ReceiptLong),
    UNITS("Unit", Icons.Filled.Devices, Icons.Outlined.Devices),
    PACKAGES("Paket", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    PROFILE("Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

private val ORDER_STATUSES = listOf(
    "menunggu_konfirmasi",
    "menunggu_pembayaran",
    "diproses",
    "berlangsung",
    "selesai",
    "ditolak",
    "dibatalkan"
)

private val SHIPPING_STATUSES = listOf(
    "belum_dikirim",
    "dalam_pengiriman",
    "terkirim"
)

private val UNIT_KONDISI = listOf("baik", "perlu_perawatan", "rusak")
private val UNIT_STATUS = listOf("aktif", "perawatan", "nonaktif")
private val PACKAGE_LAYANAN = listOf("ps_saja", "psbox")

@Composable
fun AdminHomeScreen(
    user: UserData?,
    consoles: List<ConsoleItem> = emptyList(),
    packages: List<PackageItem> = emptyList(),
    units: List<ConsoleUnit> = emptyList(),
    games: List<AdminGameItem> = emptyList(),
    rentals: List<RentalData> = emptyList(),
    isLoading: Boolean = false,
    isProcessing: Boolean = false,
    successMessage: String? = null,
    errorMessage: String? = null,
    onRefresh: () -> Unit = {},
    onLoadProfile: () -> Unit = {},
    onCreateUnit: (UnitRequest, () -> Unit) -> Unit = { _, _ -> },
    onUpdateUnit: (Int, UnitRequest, () -> Unit) -> Unit = { _, _, _ -> },
    onDeleteUnit: (Int) -> Unit = {},
    onCreatePackage: (PackageRequest, () -> Unit) -> Unit = { _, _ -> },
    onUpdatePackage: (Int, PackageRequest, () -> Unit) -> Unit = { _, _, _ -> },
    onDeletePackage: (Int) -> Unit = {},
    onCreateGame: (GameRequest, () -> Unit) -> Unit = { _, _ -> },
    onUpdateGame: (Int, GameRequest, () -> Unit) -> Unit = { _, _, _ -> },
    onDeleteGame: (Int) -> Unit = {},
    onUpdateRentalStatus: (Int, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onConfirmUnitReturn: (Int, Int) -> Unit = { _, _ -> },
    onClearMessages: () -> Unit = {},
    onOpenCustomerView: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(AdminTab.DASHBOARD) }
    var showGamesManager by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    var showUnitDialog by remember { mutableStateOf(false) }
    var editingUnit by remember { mutableStateOf<ConsoleUnit?>(null) }
    var deletingUnit by remember { mutableStateOf<ConsoleUnit?>(null) }

    var showPackageDialog by remember { mutableStateOf(false) }
    var editingPackage by remember { mutableStateOf<PackageItem?>(null) }
    var deletingPackage by remember { mutableStateOf<PackageItem?>(null) }

    var showGameDialog by remember { mutableStateOf(false) }
    var editingGame by remember { mutableStateOf<AdminGameItem?>(null) }
    var deletingGame by remember { mutableStateOf<AdminGameItem?>(null) }

    var editingRental by remember { mutableStateOf<RentalData?>(null) }

    LaunchedEffect(Unit) {
        onRefresh()
        onLoadProfile()
    }

    LaunchedEffect(successMessage) {
        if (!successMessage.isNullOrBlank()) {
            Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
            onClearMessages()
        }
    }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            onClearMessages()
        }
    }

    // === DIALOGS ===
    if (showLogoutDialog) {
        MinimalConfirmDialog(
            title = "Keluar dari akun?",
            message = "Sesi admin kamu akan diakhiri dan perlu login kembali untuk mengakses dashboard.",
            confirmLabel = "Keluar",
            confirmColor = DangerRed,
            onDismiss = { showLogoutDialog = false },
            onConfirm = { showLogoutDialog = false; onLogoutClick() }
        )
    }

    if (showUnitDialog) {
        UnitFormDialog(
            consoles = consoles,
            existingUnit = editingUnit,
            isProcessing = isProcessing,
            onDismiss = { showUnitDialog = false; editingUnit = null },
            onSave = { req ->
                val target = editingUnit
                if (target == null) {
                    onCreateUnit(req) { showUnitDialog = false }
                } else {
                    onUpdateUnit(target.idUnit, req) { showUnitDialog = false; editingUnit = null }
                }
            }
        )
    }

    deletingUnit?.let { unit ->
        MinimalConfirmDialog(
            title = "Hapus ${unit.kodeUnit}?",
            message = "Unit yang belum pernah dipesan akan dihapus permanen dari sistem.",
            confirmLabel = "Hapus",
            confirmColor = DangerRed,
            onDismiss = { deletingUnit = null },
            onConfirm = { onDeleteUnit(unit.idUnit); deletingUnit = null }
        )
    }

    if (showPackageDialog) {
        PackageFormDialog(
            consoles = consoles,
            existingPackage = editingPackage,
            isProcessing = isProcessing,
            onDismiss = { showPackageDialog = false; editingPackage = null },
            onSave = { req ->
                val target = editingPackage
                if (target == null) {
                    onCreatePackage(req) { showPackageDialog = false }
                } else {
                    onUpdatePackage(target.idPackage, req) { showPackageDialog = false; editingPackage = null }
                }
            }
        )
    }

    deletingPackage?.let { paket ->
        MinimalConfirmDialog(
            title = "Hapus ${paket.namaPaket}?",
            message = "Jika pernah dipesan pelanggan, paket otomatis dinonaktifkan agar riwayat tetap aman.",
            confirmLabel = "Hapus",
            confirmColor = DangerRed,
            onDismiss = { deletingPackage = null },
            onConfirm = { onDeletePackage(paket.idPackage); deletingPackage = null }
        )
    }

    if (showGameDialog) {
        GameFormDialog(
            consoles = consoles,
            existingGame = editingGame,
            isProcessing = isProcessing,
            onDismiss = { showGameDialog = false; editingGame = null },
            onSave = { req ->
                val target = editingGame
                if (target == null) {
                    onCreateGame(req) { showGameDialog = false }
                } else {
                    onUpdateGame(target.idGame, req) { showGameDialog = false; editingGame = null }
                }
            }
        )
    }

    deletingGame?.let { game ->
        MinimalConfirmDialog(
            title = "Hapus ${game.namaGame}?",
            message = "Game akan dihapus dari seluruh daftar konsol yang terhubung.",
            confirmLabel = "Hapus",
            confirmColor = DangerRed,
            onDismiss = { deletingGame = null },
            onConfirm = { onDeleteGame(game.idGame); deletingGame = null }
        )
    }

    editingRental?.let { rental ->
        RentalStatusDialog(
            rental = rental,
            isProcessing = isProcessing,
            onDismiss = { editingRental = null },
            onSave = { statusPesanan, statusPengiriman ->
                onUpdateRentalStatus(rental.idRental, statusPesanan, statusPengiriman) {
                    editingRental = null
                }
            }
        )
    }

    // === MAIN SCAFFOLD ===
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (showGamesManager) {
                AdminGamesContent(
                    games = games,
                    isLoading = isLoading,
                    onBack = { showGamesManager = false },
                    onRefresh = onRefresh,
                    onAddClick = { editingGame = null; showGameDialog = true },
                    onEditClick = { editingGame = it; showGameDialog = true },
                    onDeleteClick = { deletingGame = it }
                )
            } else {
                when (selectedTab) {
                    AdminTab.DASHBOARD -> AdminDashboardContent(
                        user = user,
                        consoles = consoles,
                        packages = packages,
                        units = units,
                        gamesCount = games.size,
                        rentals = rentals,
                        isLoading = isLoading,
                        onRefresh = onRefresh,
                        onGoToRentals = { selectedTab = AdminTab.RENTALS },
                        onGoToUnits = { selectedTab = AdminTab.UNITS },
                        onGoToPackages = { selectedTab = AdminTab.PACKAGES },
                        onGoToGames = { showGamesManager = true },
                        onOpenCustomerView = onOpenCustomerView
                    )

                    AdminTab.RENTALS -> AdminRentalsContent(
                        rentals = rentals,
                        isLoading = isLoading,
                        onRefresh = onRefresh,
                        onEditStatus = { editingRental = it },
                        onConfirmReturn = onConfirmUnitReturn
                    )

                    AdminTab.UNITS -> AdminUnitsContent(
                        units = units,
                        isLoading = isLoading,
                        onRefresh = onRefresh,
                        onAddClick = { editingUnit = null; showUnitDialog = true },
                        onEditClick = { editingUnit = it; showUnitDialog = true },
                        onDeleteClick = { deletingUnit = it }
                    )

                    AdminTab.PACKAGES -> AdminPackagesContent(
                        packages = packages,
                        isLoading = isLoading,
                        onRefresh = onRefresh,
                        onAddClick = { editingPackage = null; showPackageDialog = true },
                        onEditClick = { editingPackage = it; showPackageDialog = true },
                        onDeleteClick = { deletingPackage = it }
                    )

                    AdminTab.PROFILE -> AdminProfileContent(
                        user = user,
                        onOpenCustomerView = onOpenCustomerView,
                        onLogoutRequest = { showLogoutDialog = true }
                    )
                }
            }
        }

        // Bottom Navigation Bar — clean pill indicator, hairline divider
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = CardBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = !showGamesManager && selectedTab == tab
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showGamesManager = false
                                selectedTab = tab
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) SoftBlueBg else Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) BrandBlue else TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) BrandBlue else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

// =========================
// REUSABLE MINIMAL COMPONENTS
// =========================

@Composable
private fun AdminTopBar(
    title: String,
    subtitle: String,
    onRefresh: () -> Unit,
    onBack: (() -> Unit)? = null,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null
) {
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
            if (onBack != null) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceBg,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("‹", fontSize = 22.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            // Refresh icon button — subtle outlined square
            Surface(
                onClick = onRefresh,
                shape = RoundedCornerShape(10.dp),
                color = SurfaceBg,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Muat ulang",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (primaryActionLabel != null && onPrimaryAction != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Navy800,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = primaryActionLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }
        }
        HorizontalDivider(color = CardBorder, thickness = 1.dp)
    }
}

@Composable
private fun StatusPill(
    label: String,
    textColor: Color,
    bgColor: Color,
    showDot: Boolean = true
) {
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(textColor, CircleShape)
                )
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun IconActionButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    bgColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

private fun rentalStatusColors(status: String): Pair<Color, Color> {
    return when (status.lowercase()) {
        "menunggu_konfirmasi" -> Color(0xFFB45309) to Color(0xFFFEF3C7)
        "menunggu_pembayaran" -> Color(0xFFC2410C) to Color(0xFFFFEDD5)
        "diproses" -> Color(0xFF0369A1) to Color(0xFFE0F2FE)
        "berlangsung" -> Color(0xFF1D4ED8) to Color(0xFFDBEAFE)
        "selesai" -> SuccessGreen to SuccessBg
        "ditolak", "dibatalkan" -> DangerRed to DangerBg
        else -> BrandBlue to SoftBlueBg
    }
}

@Composable
private fun MinimalConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    confirmColor: Color,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        },
        text = {
            Text(message, fontSize = 13.sp, color = TextSecondary, lineHeight = 20.sp)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = confirmColor, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary, fontWeight = FontWeight.Medium)
            }
        }
    )
}

@Composable
private fun MinimalFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AccentBlue,
            unfocusedBorderColor = CardBorder,
            focusedContainerColor = SurfaceBg,
            unfocusedContainerColor = SurfaceBg,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = AccentBlue
        )
    )
}

@Composable
private fun SelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Navy800 else SurfaceBg,
        border = BorderStroke(1.dp, if (selected) Navy800 else CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) Color.White else TextPrimary,
                maxLines = 1
            )
        }
    }
}

// =========================
// TAB 1: DASHBOARD
// =========================

@Composable
private fun AdminDashboardContent(
    user: UserData?,
    consoles: List<ConsoleItem>,
    packages: List<PackageItem>,
    units: List<ConsoleUnit>,
    gamesCount: Int,
    rentals: List<RentalData>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onGoToRentals: () -> Unit,
    onGoToUnits: () -> Unit,
    onGoToPackages: () -> Unit,
    onGoToGames: () -> Unit,
    onOpenCustomerView: () -> Unit
) {
    val activeUnits = units.count { it.statusUnit.equals("aktif", ignoreCase = true) }
    val pendingOrders = rentals.count { it.statusPesanan.equals("menunggu_konfirmasi", ignoreCase = true) }
    val activePackages = packages.count { it.statusAktif == 1 }

    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Patachi Admin",
            subtitle = "Halo, ${user?.nama?.ifBlank { "Admin" } ?: "Admin"}",
            onRefresh = onRefresh
        )

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = AccentBlue,
                trackColor = SoftBlueBg
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Highlight Card tipis & bersih
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Navy800
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PESANAN MENUNGGU",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF93C5FD),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "$pendingOrders pesanan",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "dari total ${rentals.size} pesanan masuk",
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    Surface(
                        onClick = onGoToRentals,
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White
                    ) {
                        Text(
                            text = "Tinjau",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy800,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Grid statistik 2x2 flat border
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile(Modifier.weight(1f), "Unit PS", units.size.toString(), "$activeUnits aktif")
                AdminStatTile(Modifier.weight(1f), "Paket", packages.size.toString(), "$activePackages aktif")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AdminStatTile(Modifier.weight(1f), "Game", gamesCount.toString(), "terdaftar")
                AdminStatTile(Modifier.weight(1f), "Konsol", consoles.size.toString(), "jenis PS")
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Menu Pengelolaan",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    MenuListRow(Icons.AutoMirrored.Outlined.ReceiptLong, "Kelola Pesanan", "${rentals.size} pesanan pelanggan", onGoToRentals)
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuListRow(Icons.Outlined.Devices, "Kelola Unit PS", "${units.size} unit tersedia & perawatan", onGoToUnits)
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuListRow(Icons.Outlined.Inventory2, "Kelola Paket Rental", "${packages.size} paket harga & durasi", onGoToPackages)
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(horizontal = 16.dp))
                    MenuListRow(Icons.Outlined.SportsEsports, "Kelola Game", "$gamesCount game di PS4 & PS5", onGoToGames)
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                MenuListRow(Icons.Outlined.Person, "Lihat Tampilan Pelanggan", "Pratinjau halaman Home pengguna", onOpenCustomerView)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AdminStatTile(modifier: Modifier, label: String, value: String, note: String) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(note, fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(bottom = 3.dp))
            }
        }
    }
}

@Composable
private fun MenuListRow(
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
                .background(SoftBlueBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = BrandBlue, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp))
    }
}

// =========================
// TAB 2: PESANAN
// =========================

@Composable
private fun AdminRentalsContent(
    rentals: List<RentalData>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onEditStatus: (RentalData) -> Unit,
    onConfirmReturn: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Pesanan",
            subtitle = "${rentals.size} total transaksi",
            onRefresh = onRefresh
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading && rentals.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AccentBlue)
                }
                rentals.isEmpty() -> {
                    EmptyStateView("Belum ada pesanan pelanggan")
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rentals, key = { it.idRental }) { rental ->
                            val (statusColor, statusBg) = rentalStatusColors(rental.statusPesanan)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Top Row: Order ID + Semantic Status Pill
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "#${rental.idRental} · ${rental.namaPelanggan ?: rental.namaPenerima}",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = formatDisplayDateTime(rental.tanggalPemesanan),
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusPill(
                                            label = formatStatusLabel(rental.statusPesanan),
                                            textColor = statusColor,
                                            bgColor = statusBg
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Compact metadata rows
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.LocalShipping, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = formatStatusLabel(rental.statusPengiriman),
                                            fontSize = 12.sp,
                                            color = BrandBlue,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.LocationOn, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = rental.alamatPengantaran,
                                            fontSize = 12.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = DividerColor)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Item details
                                    rental.detail.forEach { d ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 3.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${d.namaPaket} · ${d.kodeUnit}",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextPrimary
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Outlined.Schedule, null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "${formatDisplayDateTime(d.tanggalMulaiSewa)} (${d.durasiJam} jam)",
                                                        fontSize = 11.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            if (d.statusPengembalian == "sudah_diambil") {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Kembali", fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                                                }
                                            } else {
                                                Surface(
                                                    onClick = { onConfirmReturn(rental.idRental, d.idDetail) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFF0FDFA),
                                                    border = BorderStroke(1.dp, Color(0xFF99F6E4))
                                                ) {
                                                    Text(
                                                        text = "Tandai Kembali",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF0F766E),
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Footer: Total + crisp white-content Button
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("Total", fontSize = 10.sp, color = TextSecondary)
                                            Text(
                                                text = formatRupiah(rental.totalHarga),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                        }
                                        Button(
                                            onClick = { onEditStatus(rental) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Navy800,
                                                contentColor = Color.White
                                            ),
                                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Edit,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Ubah Status",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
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
        }
    }
}

// =========================
// TAB 3: UNIT PS
// =========================

@Composable
private fun AdminUnitsContent(
    units: List<ConsoleUnit>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (ConsoleUnit) -> Unit,
    onDeleteClick: (ConsoleUnit) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Unit PS",
            subtitle = "${units.size} unit terdaftar",
            onRefresh = onRefresh,
            primaryActionLabel = "Tambah",
            onPrimaryAction = onAddClick
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading && units.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AccentBlue)
                }
                units.isEmpty() -> {
                    EmptyStateView("Belum ada data unit PS")
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(units, key = { it.idUnit }) { unit ->
                            val isActive = unit.statusUnit.equals("aktif", ignoreCase = true)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .background(SoftBlueBg, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.Devices, null, tint = BrandBlue, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(unit.kodeUnit, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                            StatusPill(
                                                label = (unit.statusUnit ?: "-").replaceFirstChar { it.uppercase() },
                                                textColor = if (isActive) SuccessGreen else DangerRed,
                                                bgColor = if (isActive) SuccessBg else DangerBg
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = "${unit.namaPs} · ${formatStatusLabel(unit.kondisi ?: "-")}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                        if (!unit.catatan.isNullOrBlank()) {
                                            Text(
                                                text = unit.catatan,
                                                fontSize = 11.sp,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconActionButton(
                                        icon = Icons.Outlined.Edit,
                                        contentDescription = "Edit",
                                        tint = BrandBlue,
                                        bgColor = SoftBlueBg,
                                        onClick = { onEditClick(unit) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconActionButton(
                                        icon = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus",
                                        tint = DangerRed,
                                        bgColor = DangerBg,
                                        onClick = { onDeleteClick(unit) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================
// TAB 4: PAKET
// =========================

@Composable
private fun AdminPackagesContent(
    packages: List<PackageItem>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (PackageItem) -> Unit,
    onDeleteClick: (PackageItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Paket Rental",
            subtitle = "${packages.size} paket terdaftar",
            onRefresh = onRefresh,
            primaryActionLabel = "Tambah",
            onPrimaryAction = onAddClick
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading && packages.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AccentBlue)
                }
                packages.isEmpty() -> {
                    EmptyStateView("Belum ada data paket rental")
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(packages, key = { it.idPackage }) { paket ->
                            val isActive = paket.statusAktif == 1
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = paket.namaPaket,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        StatusPill(
                                            label = if (isActive) "Aktif" else "Nonaktif",
                                            textColor = if (isActive) SuccessGreen else DangerRed,
                                            bgColor = if (isActive) SuccessBg else DangerBg
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${paket.namaPs} · ${formatStatusLabel(paket.jenisLayanan ?: "ps_saja")} · ${paket.durasiJam} jam",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    if (!paket.deskripsi.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = paket.deskripsi,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = DividerColor)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatRupiah(paket.harga),
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AccentBlue
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconActionButton(
                                                icon = Icons.Outlined.Edit,
                                                contentDescription = "Edit",
                                                tint = BrandBlue,
                                                bgColor = SoftBlueBg,
                                                onClick = { onEditClick(paket) }
                                            )
                                            IconActionButton(
                                                icon = Icons.Outlined.DeleteOutline,
                                                contentDescription = "Hapus",
                                                tint = DangerRed,
                                                bgColor = DangerBg,
                                                onClick = { onDeleteClick(paket) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================
// SUB-PAGE: KELOLA GAME
// =========================

@Composable
private fun AdminGamesContent(
    games: List<AdminGameItem>,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (AdminGameItem) -> Unit,
    onDeleteClick: (AdminGameItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Daftar Game",
            subtitle = "${games.size} game terdaftar",
            onBack = onBack,
            onRefresh = onRefresh,
            primaryActionLabel = "Tambah",
            onPrimaryAction = onAddClick
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading && games.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = AccentBlue)
                }
                games.isEmpty() -> {
                    EmptyStateView("Belum ada data game")
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(games, key = { it.idGame }) { game ->
                            val isActive = game.statusAktif == 1
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, CardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    GameThumbnail(
                                        imageUrl = game.foto,
                                        contentDescription = game.namaGame,
                                        size = 46.dp,
                                        cornerRadius = 12.dp,
                                        placeholderBg = SoftBlueBg,
                                        placeholderTint = BrandBlue
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = game.namaGame,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        if (!game.genre.isNullOrBlank()) {
                                            Text(game.genre, fontSize = 12.sp, color = TextSecondary)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            StatusPill(
                                                label = if (isActive) "Aktif" else "Nonaktif",
                                                textColor = if (isActive) SuccessGreen else DangerRed,
                                                bgColor = if (isActive) SuccessBg else DangerBg
                                            )
                                            game.consoles.forEach { ps ->
                                                Surface(
                                                    color = SurfaceBg,
                                                    shape = RoundedCornerShape(6.dp),
                                                    border = BorderStroke(1.dp, CardBorder)
                                                ) {
                                                    Text(
                                                        text = ps.replace("PlayStation ", "PS"),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = TextSecondary,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconActionButton(
                                        icon = Icons.Outlined.Edit,
                                        contentDescription = "Edit",
                                        tint = BrandBlue,
                                        bgColor = SoftBlueBg,
                                        onClick = { onEditClick(game) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    IconActionButton(
                                        icon = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Hapus",
                                        tint = DangerRed,
                                        bgColor = DangerBg,
                                        onClick = { onDeleteClick(game) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================
// TAB 5: PROFIL
// =========================

@Composable
private fun AdminProfileContent(
    user: UserData?,
    onOpenCustomerView: () -> Unit,
    onLogoutRequest: () -> Unit
) {
    val initials = user?.nama
        ?.trim()
        ?.split(" ")
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercase() }
        ?.ifBlank { "A" }
        ?: "A"

    Column(modifier = Modifier.fillMaxSize()) {
        AdminTopBar(
            title = "Profil Admin",
            subtitle = "Informasi akun & pengaturan",
            onRefresh = {}
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Navy800, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(initials, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.nama?.ifBlank { "Administrator" } ?: "Administrator",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(user?.email.orEmpty(), fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPill(
                            label = (user?.role ?: "admin").uppercase(),
                            textColor = BrandBlue,
                            bgColor = SoftBlueBg,
                            showDot = false
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    AdminInfoRow(Icons.Outlined.Person, "Nama", user?.nama ?: "-")
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                    AdminInfoRow(Icons.Outlined.Email, "Email", user?.email ?: "-")
                    HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                    AdminInfoRow(Icons.Outlined.Phone, "Nomor Telepon", user?.noTelepon?.ifBlank { "Belum diisi" } ?: "Belum diisi")
                }
            }

            Button(
                onClick = onOpenCustomerView,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Icon(Icons.Outlined.SportsEsports, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buka Tampilan Pelanggan", fontWeight = FontWeight.SemiBold, color = Color.White)
            }

            OutlinedButton(
                onClick = onLogoutRequest,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                border = BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, null, tint = DangerRed, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar dari Akun", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AdminInfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, label, tint = TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextSecondary)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}

@Composable
private fun EmptyStateView(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, fontSize = 13.sp, color = TextSecondary)
    }
}

// =========================
// DIALOGS (MODERN & CLEAN)
// =========================

@Composable
private fun UnitFormDialog(
    consoles: List<ConsoleItem>,
    existingUnit: ConsoleUnit?,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSave: (UnitRequest) -> Unit
) {
    var selectedConsoleId by remember { mutableStateOf(existingUnit?.idConsole ?: consoles.firstOrNull()?.idConsole ?: 1) }
    var kodeUnit by remember { mutableStateOf(existingUnit?.kodeUnit.orEmpty()) }
    var kondisi by remember { mutableStateOf(existingUnit?.kondisi ?: "baik") }
    var statusUnit by remember { mutableStateOf(existingUnit?.statusUnit ?: "aktif") }
    var catatan by remember { mutableStateOf(existingUnit?.catatan.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (existingUnit == null) "Tambah Unit PS" else "Edit Unit PS",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Konsol", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        consoles.forEach { console ->
                            SelectChip(
                                label = console.namaPs.replace("PlayStation ", "PS"),
                                selected = selectedConsoleId == console.idConsole,
                                onClick = { selectedConsoleId = console.idConsole }
                            )
                        }
                    }
                }

                MinimalFormField(kodeUnit, { kodeUnit = it }, "Kode Unit (cth: PS4-01)")

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Kondisi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UNIT_KONDISI.forEach { item ->
                            SelectChip(formatStatusLabel(item), kondisi == item) { kondisi = item }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        UNIT_STATUS.forEach { item ->
                            SelectChip(formatStatusLabel(item), statusUnit == item) { statusUnit = item }
                        }
                    }
                }

                MinimalFormField(catatan, { catatan = it }, "Catatan (opsional)", singleLine = false)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (kodeUnit.isNotBlank()) {
                        onSave(
                            UnitRequest(
                                idConsole = selectedConsoleId,
                                kodeUnit = kodeUnit.trim(),
                                kondisi = kondisi,
                                statusUnit = statusUnit,
                                catatan = catatan.trim().ifBlank { null }
                            )
                        )
                    }
                },
                enabled = !isProcessing && kodeUnit.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(if (isProcessing) "Menyimpan..." else "Simpan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

@Composable
private fun PackageFormDialog(
    consoles: List<ConsoleItem>,
    existingPackage: PackageItem?,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSave: (PackageRequest) -> Unit
) {
    var selectedConsoleId by remember { mutableStateOf(existingPackage?.idConsole ?: consoles.firstOrNull()?.idConsole ?: 1) }
    var namaPaket by remember { mutableStateOf(existingPackage?.namaPaket.orEmpty()) }
    var jenisLayanan by remember { mutableStateOf(existingPackage?.jenisLayanan ?: "ps_saja") }
    var durasiJam by remember { mutableStateOf(existingPackage?.durasiJam?.toString() ?: "12") }
    var harga by remember { mutableStateOf(existingPackage?.harga?.toLong()?.toString().orEmpty()) }
    var deskripsi by remember { mutableStateOf(existingPackage?.deskripsi.orEmpty()) }
    var statusAktif by remember { mutableStateOf((existingPackage?.statusAktif ?: 1) == 1) }

    val valid = namaPaket.isNotBlank() && (durasiJam.toIntOrNull() ?: 0) > 0 && (harga.toDoubleOrNull() ?: 0.0) > 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (existingPackage == null) "Tambah Paket" else "Edit Paket",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Konsol", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        consoles.forEach { console ->
                            SelectChip(
                                label = console.namaPs.replace("PlayStation ", "PS"),
                                selected = selectedConsoleId == console.idConsole,
                                onClick = { selectedConsoleId = console.idConsole }
                            )
                        }
                    }
                }

                MinimalFormField(namaPaket, { namaPaket = it }, "Nama Paket")

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Jenis Layanan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PACKAGE_LAYANAN.forEach { item ->
                            SelectChip(formatStatusLabel(item), jenisLayanan == item) { jenisLayanan = item }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MinimalFormField(durasiJam, { durasiJam = it.filter(Char::isDigit) }, "Durasi (Jam)", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                    MinimalFormField(harga, { harga = it.filter(Char::isDigit) }, "Harga (Rp)", Modifier.weight(1f), keyboardType = KeyboardType.Number)
                }

                MinimalFormField(deskripsi, { deskripsi = it }, "Deskripsi (opsional)", singleLine = false)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Aktif", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Switch(checked = statusAktif, onCheckedChange = { statusAktif = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (valid) {
                        onSave(
                            PackageRequest(
                                idConsole = selectedConsoleId,
                                namaPaket = namaPaket.trim(),
                                jenisLayanan = jenisLayanan,
                                durasiJam = durasiJam.toInt(),
                                harga = harga.toDouble(),
                                deskripsi = deskripsi.trim().ifBlank { null },
                                statusAktif = if (statusAktif) 1 else 0
                            )
                        )
                    }
                },
                enabled = !isProcessing && valid,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(if (isProcessing) "Menyimpan..." else "Simpan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

@Composable
private fun GameFormDialog(
    consoles: List<ConsoleItem>,
    existingGame: AdminGameItem?,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSave: (GameRequest) -> Unit
) {
    var namaGame by remember { mutableStateOf(existingGame?.namaGame.orEmpty()) }
    var genre by remember { mutableStateOf(existingGame?.genre.orEmpty()) }
    var deskripsi by remember { mutableStateOf(existingGame?.deskripsi.orEmpty()) }
    var foto by remember { mutableStateOf(existingGame?.foto.orEmpty()) }
    var statusAktif by remember { mutableStateOf((existingGame?.statusAktif ?: 1) == 1) }
    var selectedConsoleIds by remember {
        mutableStateOf(
            existingGame?.consoleIds?.toSet()
                ?: consoles.firstOrNull()?.let { setOf(it.idConsole) }
                ?: emptySet()
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = if (existingGame == null) "Tambah Game" else "Edit Game",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MinimalFormField(namaGame, { namaGame = it }, "Nama Game")
                MinimalFormField(genre, { genre = it }, "Genre (cth: Sports, Action)")
                MinimalFormField(deskripsi, { deskripsi = it }, "Deskripsi (opsional)", singleLine = false)
                MinimalFormField(foto, { foto = it }, "URL Gambar Langsung (opsional)")
                Text(
                    text = "Gunakan link langsung file gambar (akhiran .jpg / .png / .webp), bukan link halaman web.",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tersedia di Konsol", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        consoles.forEach { console ->
                            val selected = selectedConsoleIds.contains(console.idConsole)
                            SelectChip(
                                label = console.namaPs.replace("PlayStation ", "PS"),
                                selected = selected,
                                onClick = {
                                    selectedConsoleIds = if (selected) {
                                        selectedConsoleIds - console.idConsole
                                    } else {
                                        selectedConsoleIds + console.idConsole
                                    }
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Status Aktif", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                    Switch(checked = statusAktif, onCheckedChange = { statusAktif = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (namaGame.isNotBlank()) {
                        onSave(
                            GameRequest(
                                namaGame = namaGame.trim(),
                                genre = genre.trim().ifBlank { null },
                                deskripsi = deskripsi.trim().ifBlank { null },
                                foto = foto.trim().ifBlank { null },
                                statusAktif = if (statusAktif) 1 else 0,
                                consoleIds = selectedConsoleIds.toList()
                            )
                        )
                    }
                },
                enabled = !isProcessing && namaGame.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(if (isProcessing) "Menyimpan..." else "Simpan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}

@Composable
private fun RentalStatusDialog(
    rental: RentalData,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var statusPesanan by remember { mutableStateOf(rental.statusPesanan) }
    var statusPengiriman by remember { mutableStateOf(rental.statusPengiriman) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text("Ubah Status #${rental.idRental}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status Pesanan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    ORDER_STATUSES.chunked(2).forEach { rowItems ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEach { status ->
                                SelectChip(formatStatusLabel(status), statusPesanan == status) {
                                    statusPesanan = status
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status Pengiriman", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SHIPPING_STATUSES.forEach { status ->
                            SelectChip(formatStatusLabel(status), statusPengiriman == status) {
                                statusPengiriman = status
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(statusPesanan, statusPengiriman) },
                enabled = !isProcessing,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy800, contentColor = Color.White),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text(if (isProcessing) "Menyimpan..." else "Simpan", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal", color = TextSecondary) }
        }
    )
}
