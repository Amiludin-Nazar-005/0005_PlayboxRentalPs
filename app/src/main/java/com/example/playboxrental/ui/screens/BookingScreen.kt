package com.example.playboxrental.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.CreateRentalResponseData
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.data.model.UserData
import com.example.playboxrental.util.formatRupiah
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    packageItem: PackageItem?,
    currentUser: UserData? = null,
    availableUnits: List<ConsoleUnit> = emptyList(),
    isLoadingUnits: Boolean = false,
    availabilityChecked: Boolean = false,
    isSubmitting: Boolean = false,
    bookingSuccess: CreateRentalResponseData? = null,
    errorMessage: String? = null,
    onCheckAvailability: (mulai: String, selesai: String, namaPs: String) -> Unit = { _, _, _ -> },
    onSubmitBooking: (
        namaPenerima: String,
        noTeleponPenerima: String,
        alamatPengantaran: String,
        catatan: String?,
        idUnit: Int,
        idPackage: Int,
        tanggalMulaiSewa: String,
        tanggalSelesaiSewa: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onBackClick: () -> Unit = {},
    onBookingDone: () -> Unit = {},
    onClearError: () -> Unit = {},
    onClearBookingResult: () -> Unit = {}
) {
    val context = LocalContext.current

    val navy800 = Color(0xFF10254A)
    val accentBlue = Color(0xFF2874D0)
    val bg = Color(0xFFF6F8FB)
    val border = Color(0xFFE6ECF3)
    val textPrimary = Color(0xFF0F172A)
    val textSecondary = Color(0xFF64748B)
    val softBlue = Color(0xFFEEF4FC)

    val durasiJam = packageItem?.durasiJam ?: 12
    val namaPs = packageItem?.namaPs ?: ""

    var nama by remember(currentUser?.nama) { mutableStateOf(currentUser?.nama.orEmpty()) }
    var telepon by remember(currentUser?.noTelepon) { mutableStateOf(currentUser?.noTelepon.orEmpty()) }
    var alamat by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }

    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedHour by remember { mutableStateOf<Int?>(null) }
    var selectedMinute by remember { mutableStateOf<Int?>(null) }

    var tanggalTampil by remember { mutableStateOf("") }
    var jamTampil by remember { mutableStateOf("") }
    var mulaiApiFormat by remember { mutableStateOf("") }
    var selesaiApiFormat by remember { mutableStateOf("") }
    var selesaiTampil by remember { mutableStateOf("") }

    var selectedUnitId by remember { mutableStateOf<Int?>(null) }

    var tampilkanKalender by remember { mutableStateOf(false) }
    var tampilkanJam by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState(is24Hour = true)

    var sudahDiperiksa by remember { mutableStateOf(false) }

    LaunchedEffect(errorMessage) {
        if (!errorMessage.isNullOrBlank()) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            onClearError()
        }
    }

    LaunchedEffect(availableUnits) {
        if (selectedUnitId != null && availableUnits.none { it.idUnit == selectedUnitId }) {
            selectedUnitId = null
        }
        if (selectedUnitId == null && availableUnits.size == 1) {
            selectedUnitId = availableUnits.first().idUnit
        }
    }

    fun updateScheduleAndCheckAvailability(millis: Long?, hour: Int?, minute: Int?) {
        if (millis == null || hour == null || minute == null) return

        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }

        val startCal = Calendar.getInstance().apply {
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                hour,
                minute,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }

        val endCal = (startCal.clone() as Calendar).apply {
            add(Calendar.HOUR_OF_DAY, durasiJam)
        }

        val apiFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val displayFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

        mulaiApiFormat = apiFormatter.format(startCal.time)
        selesaiApiFormat = apiFormatter.format(endCal.time)
        selesaiTampil = displayFormatter.format(endCal.time)

        selectedUnitId = null
        onCheckAvailability(mulaiApiFormat, selesaiApiFormat, namaPs)
    }

    val namaError = nama.trim().length < 3
    val teleponError = telepon.length !in 10..15
    val alamatError = alamat.trim().length < 10
    val tanggalError = mulaiApiFormat.isBlank() || selesaiApiFormat.isBlank()
    val unitError = selectedUnitId == null
    val formValid = !namaError && !teleponError && !alamatError && !tanggalError && !unitError && packageItem != null

    // Dialog sukses
    if (bookingSuccess != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Berhasil",
                    tint = Color(0xFF15803D),
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text("Pemesanan Berhasil", fontWeight = FontWeight.Bold, color = textPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pesanan #${bookingSuccess.idRental} berhasil dibuat dan sedang menunggu konfirmasi.",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total: ${formatRupiah(bookingSuccess.totalHarga)}",
                        fontWeight = FontWeight.Bold,
                        color = accentBlue,
                        fontSize = 15.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearBookingResult()
                        onBookingDone()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = navy800),
                    shape = RoundedCornerShape(10.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("Lihat Pesanan", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    // DatePicker
    if (tampilkanKalender) {
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            selectedDateMillis = millis
                            val formatter = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("id-ID")).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalTampil = formatter.format(Date(millis))
                            tampilkanKalender = false
                            updateScheduleAndCheckAvailability(millis, selectedHour, selectedMinute)
                        }
                    }
                ) { Text("Pilih", color = accentBlue, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) { Text("Batal", color = textSecondary) }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = Color.White,
                    titleContentColor = navy800,
                    headlineContentColor = navy800,
                    selectedDayContainerColor = navy800,
                    selectedDayContentColor = Color.White,
                    todayContentColor = accentBlue,
                    todayDateBorderColor = accentBlue
                )
            )
        }
    }

    // TimePicker
    if (tampilkanJam) {
        AlertDialog(
            onDismissRequest = { tampilkanJam = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp),
            title = { Text("Pilih Jam Pengantaran", color = textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = softBlue,
                        selectorColor = navy800,
                        containerColor = Color.White,
                        clockDialSelectedContentColor = Color.White,
                        timeSelectorSelectedContainerColor = navy800,
                        timeSelectorSelectedContentColor = Color.White,
                        timeSelectorUnselectedContainerColor = softBlue
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute
                        jamTampil = String.format(Locale.getDefault(), "%02d:%02d", timePickerState.hour, timePickerState.minute)
                        tampilkanJam = false
                        updateScheduleAndCheckAvailability(selectedDateMillis, selectedHour, selectedMinute)
                    }
                ) { Text("Pilih", color = accentBlue, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanJam = false }) { Text("Batal", color = textSecondary) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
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
                    Text("Form Pemesanan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                    Text("Lengkapi data dan jadwal pengantaran", fontSize = 12.sp, color = textSecondary)
                }
            }
            HorizontalDivider(color = border, thickness = 1.dp)
        }

        // Scrollable form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ringkasan Paket
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("RINGKASAN PAKET", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textSecondary, letterSpacing = 0.8.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(packageItem?.namaPaket ?: "-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("${packageItem?.namaPs ?: "-"} · $durasiJam jam", fontSize = 12.sp, color = textSecondary)
                    }
                    Text(
                        text = if (packageItem != null) formatRupiah(packageItem.harga) else "-",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentBlue
                    )
                }
            }

            // Data Penerima Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Data Penerima", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)

                    BookingField(
                        label = "Nama Penerima",
                        value = nama,
                        onValueChange = { nama = it },
                        placeholder = "Masukkan nama lengkap penerima",
                        isError = sudahDiperiksa && namaError,
                        errorMessage = "Nama penerima minimal 3 karakter."
                    )

                    BookingField(
                        label = "Nomor Telepon",
                        value = telepon,
                        onValueChange = { telepon = it.filter { ch -> ch.isDigit() } },
                        placeholder = "08xxxxxxxxxx",
                        keyboardType = KeyboardType.Phone,
                        isError = sudahDiperiksa && teleponError,
                        errorMessage = "Nomor telepon minimal 10 angka."
                    )

                    BookingField(
                        label = "Alamat Pengantaran",
                        value = alamat,
                        onValueChange = { alamat = it },
                        placeholder = "Jalan, nomor rumah, patokan",
                        isError = sudahDiperiksa && alamatError,
                        errorMessage = "Alamat pengantaran minimal 10 karakter.",
                        singleLine = false
                    )
                }
            }

            // Jadwal & Unit Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Jadwal Pengantaran", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = textPrimary)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PickerFieldCard(
                            modifier = Modifier.weight(1f),
                            label = "Tanggal",
                            value = tanggalTampil.ifBlank { "Pilih tanggal" },
                            hasValue = tanggalTampil.isNotBlank(),
                            icon = Icons.Outlined.CalendarMonth,
                            onClick = { tampilkanKalender = true }
                        )
                        PickerFieldCard(
                            modifier = Modifier.weight(1f),
                            label = "Jam",
                            value = jamTampil.ifBlank { "Pilih jam" },
                            hasValue = jamTampil.isNotBlank(),
                            icon = Icons.Outlined.AccessTime,
                            onClick = { tampilkanJam = true }
                        )
                    }

                    if (sudahDiperiksa && tanggalError) {
                        Text(
                            text = "Tanggal dan jam pengantaran wajib dipilih.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }

                    if (selesaiTampil.isNotBlank()) {
                        Surface(
                            color = softBlue,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Estimasi selesai: $selesaiTampil ($durasiJam jam)",
                                fontSize = 12.sp,
                                color = navy800,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFFEDF1F7))

                    Text("Pilih Unit $namaPs", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)

                    when {
                        mulaiApiFormat.isBlank() -> {
                            Text(
                                text = "Pilih tanggal dan jam di atas untuk mengecek unit tersedia.",
                                fontSize = 12.sp,
                                color = textSecondary
                            )
                        }

                        isLoadingUnits -> {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = accentBlue, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mengecek ketersediaan...", fontSize = 12.sp, color = textSecondary)
                            }
                        }

                        availabilityChecked && availableUnits.isEmpty() -> {
                            Surface(color = Color(0xFFFEF2F2), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Tidak ada unit $namaPs tersedia pada jadwal tersebut.",
                                    fontSize = 12.sp,
                                    color = Color(0xFFDC2626),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        availableUnits.isNotEmpty() -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                availableUnits.forEach { unit ->
                                    val isSelected = selectedUnitId == unit.idUnit
                                    Surface(
                                        onClick = { selectedUnitId = unit.idUnit },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) softBlue else bg,
                                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accentBlue else border)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.Devices, null, tint = if (isSelected) accentBlue else textSecondary, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(unit.kodeUnit, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                                                Text("${unit.namaPs} · ${unit.kondisi ?: "baik"}", fontSize = 11.sp, color = textSecondary)
                                            }
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { selectedUnitId = unit.idUnit },
                                                colors = RadioButtonDefaults.colors(selectedColor = accentBlue)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (sudahDiperiksa && unitError && mulaiApiFormat.isNotBlank()) {
                        Text(
                            text = "Silakan pilih salah satu unit yang tersedia.",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Catatan Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    BookingField(
                        label = "Catatan (Opsional)",
                        value = catatan,
                        onValueChange = { catatan = it },
                        placeholder = "Tambahkan catatan jika ada...",
                        singleLine = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Bottom submit bar
        Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
            HorizontalDivider(color = border, thickness = 1.dp)
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Button(
                    onClick = {
                        sudahDiperiksa = true
                        if (formValid && selectedUnitId != null) {
                            onSubmitBooking(
                                nama.trim(),
                                telepon.trim(),
                                alamat.trim(),
                                catatan.trim().ifBlank { null },
                                selectedUnitId!!,
                                packageItem.idPackage,
                                mulaiApiFormat,
                                selesaiApiFormat
                            )
                        } else {
                            Toast.makeText(context, "Mohon lengkapi data pemesanan dan pilih unit", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = navy800,
                        contentColor = Color.White,
                        disabledContainerColor = navy800.copy(alpha = 0.6f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Buat Pemesanan", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerFieldCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    hasValue: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF6F8FB),
        border = BorderStroke(1.dp, Color(0xFFE6ECF3))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontSize = 11.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = value,
                    fontSize = 12.sp,
                    fontWeight = if (hasValue) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (hasValue) Color(0xFF0F172A) else Color(0xFF94A3B8),
                    modifier = Modifier.weight(1f)
                )
                Icon(icon, null, tint = Color(0xFF2874D0), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun BookingField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String = "",
    singleLine: Boolean = true
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F172A)
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .bringIntoViewRequester(bringIntoViewRequester)
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        coroutineScope.launch { bringIntoViewRequester.bringIntoView() }
                    }
                },
            placeholder = { Text(placeholder, fontSize = 12.sp, color = Color(0xFF94A3B8)) },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF2874D0),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedContainerColor = Color(0xFFF6F8FB),
                unfocusedContainerColor = Color(0xFFF6F8FB),
                focusedTextColor = Color(0xFF0F172A),
                unfocusedTextColor = Color(0xFF0F172A),
                cursorColor = Color(0xFF2874D0)
            )
        )
        if (isError) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
