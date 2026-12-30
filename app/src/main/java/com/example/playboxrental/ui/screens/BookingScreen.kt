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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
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

    val durasiJam = packageItem?.durasiJam ?: 12
    val namaPs = packageItem?.namaPs ?: ""

    // Data formulir pemesanan (auto-fill dari profil jika tersedia)
    var nama by remember(currentUser?.nama) { mutableStateOf(currentUser?.nama.orEmpty()) }
    var telepon by remember(currentUser?.noTelepon) { mutableStateOf(currentUser?.noTelepon.orEmpty()) }
    var alamat by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }

    // State tanggal dan jam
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

    // Reset pilihan unit bila hasil availability berubah
    LaunchedEffect(availableUnits) {
        if (selectedUnitId != null && availableUnits.none { it.idUnit == selectedUnitId }) {
            selectedUnitId = null
        }
        if (selectedUnitId == null && availableUnits.size == 1) {
            selectedUnitId = availableUnits.first().idUnit
        }
    }

    // Hitung format API (YYYY-MM-DD HH:MM:SS) & cek ketersediaan unit otomatis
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
        val displayFormatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))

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

    // Dialog sukses pemesanan
    if (bookingSuccess != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Color.White,
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Berhasil",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Pemesanan Berhasil!",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF10254A)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pesanan #${bookingSuccess.idRental} berhasil dibuat dan sedang menunggu konfirmasi.",
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Total Harga: ${formatRupiah(bookingSuccess.totalHarga)}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2874D0),
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Status: Menunggu Konfirmasi",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearBookingResult()
                        onBookingDone()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2874D0)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Lihat Riwayat Pesanan", color = Color.White)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FC))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {

        Spacer(modifier = Modifier.height(12.dp))

        // DATE PICKER
        if (tampilkanKalender) {
            DatePickerDialog(
                onDismissRequest = { tampilkanKalender = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val millis = datePickerState.selectedDateMillis
                            if (millis != null) {
                                selectedDateMillis = millis
                                val formatter = SimpleDateFormat(
                                    "dd MMMM yyyy",
                                    Locale("id", "ID")
                                ).apply {
                                    timeZone = TimeZone.getTimeZone("UTC")
                                }
                                tanggalTampil = formatter.format(Date(millis))
                                tampilkanKalender = false
                                updateScheduleAndCheckAvailability(millis, selectedHour, selectedMinute)
                            }
                        }
                    ) {
                        Text("Pilih")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { tampilkanKalender = false }) {
                        Text("Batal")
                    }
                }
            ) {
                DatePicker(
                    state = datePickerState,
                    colors = DatePickerDefaults.colors(
                        containerColor = Color.White,
                        titleContentColor = Color(0xFF10254A),
                        headlineContentColor = Color(0xFF10254A),
                        weekdayContentColor = Color(0xFF10254A),
                        subheadContentColor = Color(0xFF10254A),
                        yearContentColor = Color(0xFF10254A),
                        currentYearContentColor = Color(0xFF2874D0),
                        selectedYearContentColor = Color.White,
                        selectedYearContainerColor = Color(0xFF2874D0),
                        dayContentColor = Color(0xFF10254A),
                        disabledDayContentColor = Color(0xFFB8C7DC),
                        selectedDayContentColor = Color.White,
                        selectedDayContainerColor = Color(0xFF2874D0),
                        todayContentColor = Color(0xFF2874D0),
                        todayDateBorderColor = Color(0xFF2874D0)
                    )
                )
            }
        }

        // TIME PICKER
        if (tampilkanJam) {
            AlertDialog(
                onDismissRequest = { tampilkanJam = false },
                containerColor = Color.White,
                title = {
                    Text(
                        text = "Pilih Jam Pengantaran",
                        color = Color(0xFF10254A),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                text = {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = Color(0xFFEAF1FC),
                            selectorColor = Color(0xFF2874D0),
                            containerColor = Color.White,
                            clockDialSelectedContentColor = Color.White,
                            clockDialUnselectedContentColor = Color(0xFF10254A),
                            periodSelectorSelectedContainerColor = Color(0xFF2874D0),
                            periodSelectorSelectedContentColor = Color.White,
                            periodSelectorUnselectedContainerColor = Color(0xFFEAF1FC),
                            periodSelectorUnselectedContentColor = Color(0xFF10254A),
                            timeSelectorSelectedContainerColor = Color(0xFF2874D0),
                            timeSelectorSelectedContentColor = Color.White,
                            timeSelectorUnselectedContainerColor = Color(0xFFEAF1FC),
                            timeSelectorUnselectedContentColor = Color(0xFF10254A)
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedHour = timePickerState.hour
                            selectedMinute = timePickerState.minute
                            jamTampil = String.format(
                                Locale.getDefault(),
                                "%02d:%02d",
                                timePickerState.hour,
                                timePickerState.minute
                            )
                            tampilkanJam = false
                            updateScheduleAndCheckAvailability(selectedDateMillis, selectedHour, selectedMinute)
                        }
                    ) {
                        Text("Pilih")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { tampilkanJam = false }) {
                        Text("Batal")
                    }
                }
            )
        }

        // HEADER
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(
                    Color(0xFF10254A),
                    RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            TextButton(
                onClick = onBackClick,
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    "← Kembali",
                    color = Color.White
                )
            }

            Text(
                text = "Form Pemesanan",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Lengkapi data dan pilih unit yang tersedia.",
                fontSize = 12.sp,
                color = Color(0xFFD5E0F2)
            )
        }

        // FORM YANG BISA DI-SCROLL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // RINGKASAN PAKET
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Ringkasan Paket",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10254A)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        packageItem?.namaPaket ?: "Paket belum dipilih",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10254A)
                    )

                    Text(
                        "${packageItem?.namaPs ?: "-"} • Durasi: $durasiJam Jam",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        if (packageItem != null) formatRupiah(packageItem.harga) else "-",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2874D0)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                "Data Penerima",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF10254A)
            )

            Spacer(modifier = Modifier.height(12.dp))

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
                onValueChange = {
                    telepon = it.filter { char -> char.isDigit() }
                },
                placeholder = "08xxxxxxxxxx",
                keyboardType = KeyboardType.Phone,
                isError = sudahDiperiksa && teleponError,
                errorMessage = "Nomor telepon minimal 10 angka."
            )

            BookingField(
                label = "Alamat Pengantaran",
                value = alamat,
                onValueChange = { alamat = it },
                placeholder = "Masukkan alamat lengkap pengantaran",
                isError = sudahDiperiksa && alamatError,
                errorMessage = "Alamat pengantaran minimal 10 karakter.",
                singleLine = false
            )

            // TANGGAL DAN JAM
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    "Tanggal Pengantaran",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF10254A)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = tanggalTampil,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { tampilkanKalender = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color(0xFF10254A),
                        disabledContainerColor = Color.White,
                        disabledBorderColor = Color(0xFFB8C7DC),
                        disabledTrailingIconColor = Color(0xFF2874D0),
                        disabledPlaceholderColor = Color(0xFF8996A8)
                    ),
                    placeholder = {
                        Text(
                            text = "Pilih Tanggal Pengantaran",
                            color = Color(0xFF10254A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Pilih tanggal",
                            tint = Color(0xFF2874D0)
                        )
                    },
                    shape = RoundedCornerShape(10.dp)
                )

                if (sudahDiperiksa && tanggalTampil.isBlank()) {
                    Text(
                        "Tanggal pengantaran wajib dipilih.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Jam Pengantaran",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF10254A)
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = jamTampil,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { tampilkanJam = true },
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = Color(0xFF10254A),
                        disabledContainerColor = Color.White,
                        disabledBorderColor = Color(0xFFB8C7DC),
                        disabledTrailingIconColor = Color(0xFF2874D0),
                        disabledPlaceholderColor = Color(0xFF8996A8)
                    ),
                    placeholder = {
                        Text(
                            text = "Pilih Jam Pengantaran",
                            color = Color(0xFF10254A),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = "Pilih jam",
                            tint = Color(0xFF2874D0)
                        )
                    },
                    shape = RoundedCornerShape(10.dp)
                )

                if (sudahDiperiksa && jamTampil.isBlank()) {
                    Text(
                        "Jam pengantaran wajib dipilih.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp
                    )
                }

                if (selesaiTampil.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Estimasi selesai: $selesaiTampil ($durasiJam Jam)",
                        fontSize = 12.sp,
                        color = Color(0xFF2874D0),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // PILIH UNIT TERSEDIA DARI BACKEND
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Pilih Unit $namaPs",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF10254A)
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                mulaiApiFormat.isBlank() -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEAF1FC)
                    ) {
                        Text(
                            text = "Pilih tanggal dan jam terlebih dahulu untuk mengecek unit yang tersedia.",
                            fontSize = 12.sp,
                            color = Color(0xFF10254A),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                isLoadingUnits -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF2874D0),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Mengecek ketersediaan unit...",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }

                availabilityChecked && availableUnits.isEmpty() -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2)
                    ) {
                        Text(
                            text = "Tidak ada unit $namaPs tersedia pada jadwal tersebut. Silakan pilih waktu lain.",
                            fontSize = 12.sp,
                            color = Color(0xFF991B1B),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                availableUnits.isNotEmpty() -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableUnits.forEach { unit ->
                            val isSelected = selectedUnitId == unit.idUnit
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedUnitId = unit.idUnit },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFFEAF1FC) else Color.White,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) Color(0xFF2874D0) else Color(0xFFB8C7DC)
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = unit.kodeUnit,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF10254A),
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "${unit.namaPs} • Kondisi: ${unit.kondisi ?: "baik"}",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedUnitId = unit.idUnit },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF2874D0)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (sudahDiperiksa && unitError && mulaiApiFormat.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Silakan pilih salah satu unit yang tersedia.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            BookingField(
                label = "Catatan (Opsional)",
                value = catatan,
                onValueChange = { catatan = it },
                placeholder = "Tambahkan catatan jika ada...",
                singleLine = false
            )

            Spacer(modifier = Modifier.height(20.dp))

            // TOMBOL PESAN SEKARANG
            Button(
                onClick = {
                    sudahDiperiksa = true
                    if (formValid && packageItem != null && selectedUnitId != null) {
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
                        Toast.makeText(
                            context,
                            "Mohon lengkapi semua data pemesanan dan pilih unit",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2874D0),
                    disabledContainerColor = Color(0xFF2874D0).copy(alpha = 0.6f)
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        "Buat Pemesanan",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF10254A)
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
                        coroutineScope.launch {
                            bringIntoViewRequester.bringIntoView()
                        }
                    }
                },
            placeholder = {
                Text(
                    placeholder,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            isError = isError,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF2874D0),
                unfocusedBorderColor = Color(0xFFB8C7DC),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedTextColor = Color(0xFF10254A),
                unfocusedTextColor = Color(0xFF10254A),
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
