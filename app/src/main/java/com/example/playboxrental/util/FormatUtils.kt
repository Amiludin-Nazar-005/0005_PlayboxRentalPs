package com.example.playboxrental.util

import com.example.playboxrental.data.model.ErrorResponse
import com.google.gson.Gson
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount).replace("Rp", "Rp")
}

fun formatStatusLabel(status: String): String {
    return when (status.lowercase()) {
        "menunggu_konfirmasi" -> "Menunggu Konfirmasi"
        "menunggu_pembayaran" -> "Menunggu Pembayaran"
        "diproses" -> "Diproses"
        "ditolak" -> "Ditolak"
        "berlangsung" -> "Sedang Berlangsung"
        "selesai" -> "Selesai"
        "dibatalkan" -> "Dibatalkan"
        "belum_dikirim" -> "Belum Dikirim"
        "dalam_pengiriman" -> "Dalam Pengiriman"
        "terkirim" -> "Terkirim"
        "menunggu_pengambilan" -> "Menunggu Pengambilan"
        "sudah_diambil" -> "Sudah Diambil"
        "perlu_perawatan" -> "Perlu Perawatan"
        "ps_saja" -> "PS Saja"
        "psbox" -> "PSBox"
        else -> status.replace("_", " ").replaceFirstChar { it.uppercase() }
    }
}

fun formatDisplayDateTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    val cleaned = raw.replace("T", " ").substringBefore(".")
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        val date: Date? = inputFormat.parse(cleaned)
        if (date != null) outputFormat.format(date) else cleaned
    } catch (_: Exception) {
        cleaned
    }
}

fun parseErrorMessage(response: Response<*>): String {
    return try {
        val errorBody = response.errorBody()?.string()
        if (!errorBody.isNullOrBlank()) {
            val parsed = Gson().fromJson(errorBody, ErrorResponse::class.java)
            parsed.message ?: "Terjadi kesalahan (${response.code()})"
        } else {
            "Terjadi kesalahan (${response.code()})"
        }
    } catch (_: Exception) {
        "Terjadi kesalahan (${response.code()})"
    }
}
