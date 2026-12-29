package com.example.playboxrental.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val status: String,
    val message: String,
    val data: T? = null
)

data class RentalListResponse(
    val status: String,
    val message: String,
    @SerializedName("jumlah_pesanan")
    val jumlahPesanan: Int = 0,
    val data: List<RentalData> = emptyList()
)

data class UnitAvailabilityResponse(
    val status: String,
    val message: String,
    @SerializedName("jumlah_unit_tersedia")
    val jumlahUnitTersedia: Int = 0,
    val data: List<ConsoleUnit> = emptyList()
)

data class ErrorResponse(
    val status: String? = null,
    val message: String? = null
)

// Auth
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("no_telepon")
    val noTelepon: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    @SerializedName("id_user")
    val idUser: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_telepon")
    val noTelepon: String? = null,
    val role: String = "pelanggan",
    val token: String? = null
)

// Consoles
data class ConsoleItem(
    @SerializedName("id_console")
    val idConsole: Int,
    @SerializedName("nama_ps")
    val namaPs: String,
    val deskripsi: String? = null
)

// Packages
data class PackageItem(
    @SerializedName("id_package")
    val idPackage: Int,
    @SerializedName("id_console")
    val idConsole: Int = 0,
    @SerializedName("nama_paket")
    val namaPaket: String,
    @SerializedName("jenis_layanan")
    val jenisLayanan: String? = null,
    @SerializedName("durasi_jam")
    val durasiJam: Int,
    val harga: Double,
    val deskripsi: String? = null,
    @SerializedName("status_aktif")
    val statusAktif: Int = 1,
    @SerializedName("nama_ps")
    val namaPs: String
)

data class PackageRequest(
    @SerializedName("id_console")
    val idConsole: Int,
    @SerializedName("nama_paket")
    val namaPaket: String,
    @SerializedName("jenis_layanan")
    val jenisLayanan: String,
    @SerializedName("durasi_jam")
    val durasiJam: Int,
    val harga: Double,
    val deskripsi: String? = null,
    @SerializedName("status_aktif")
    val statusAktif: Int = 1
)

// Games
data class GameItem(
    @SerializedName("id_game")
    val idGame: Int,
    @SerializedName("nama_game")
    val namaGame: String,
    val genre: String? = null,
    val deskripsi: String? = null,
    val foto: String? = null,
    @SerializedName("nama_ps")
    val namaPs: String? = null
)

data class AdminGameItem(
    @SerializedName("id_game")
    val idGame: Int,
    @SerializedName("nama_game")
    val namaGame: String,
    val genre: String? = null,
    val deskripsi: String? = null,
    val foto: String? = null,
    @SerializedName("status_aktif")
    val statusAktif: Int = 1,
    @SerializedName("console_ids")
    val consoleIds: List<Int> = emptyList(),
    val consoles: List<String> = emptyList()
)

data class GameRequest(
    @SerializedName("nama_game")
    val namaGame: String,
    val genre: String? = null,
    val deskripsi: String? = null,
    val foto: String? = null,
    @SerializedName("status_aktif")
    val statusAktif: Int = 1,
    @SerializedName("console_ids")
    val consoleIds: List<Int> = emptyList()
)

// Console Units
data class ConsoleUnit(
    @SerializedName("id_unit")
    val idUnit: Int,
    @SerializedName("id_console")
    val idConsole: Int = 0,
    @SerializedName("kode_unit")
    val kodeUnit: String,
    val kondisi: String? = null,
    @SerializedName("status_unit")
    val statusUnit: String? = null,
    val catatan: String? = null,
    @SerializedName("nama_ps")
    val namaPs: String
)

data class UnitRequest(
    @SerializedName("id_console")
    val idConsole: Int,
    @SerializedName("kode_unit")
    val kodeUnit: String,
    val kondisi: String,
    @SerializedName("status_unit")
    val statusUnit: String,
    val catatan: String? = null
)

// Rentals
data class CreateRentalItemRequest(
    @SerializedName("id_unit")
    val idUnit: Int,
    @SerializedName("id_package")
    val idPackage: Int,
    @SerializedName("tanggal_mulai_sewa")
    val tanggalMulaiSewa: String,
    @SerializedName("tanggal_selesai_sewa")
    val tanggalSelesaiSewa: String
)

data class CreateRentalRequest(
    @SerializedName("nama_penerima")
    val namaPenerima: String,
    @SerializedName("no_telepon_penerima")
    val noTeleponPenerima: String,
    @SerializedName("alamat_pengantaran")
    val alamatPengantaran: String,
    val catatan: String? = null,
    val items: List<CreateRentalItemRequest>
)

data class CreateRentalResponseData(
    @SerializedName("id_rental")
    val idRental: Int,
    @SerializedName("id_user")
    val idUser: Int,
    @SerializedName("total_unit")
    val totalUnit: Int,
    @SerializedName("total_harga")
    val totalHarga: Double,
    @SerializedName("ongkos_kirim")
    val ongkosKirim: Double,
    @SerializedName("status_pesanan")
    val statusPesanan: String,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String
)

data class RentalDetailItem(
    @SerializedName("id_detail")
    val idDetail: Int,
    @SerializedName("id_unit")
    val idUnit: Int,
    @SerializedName("kode_unit")
    val kodeUnit: String,
    @SerializedName("nama_ps")
    val namaPs: String,
    @SerializedName("nama_paket")
    val namaPaket: String,
    @SerializedName("jenis_layanan")
    val jenisLayanan: String? = null,
    @SerializedName("durasi_jam")
    val durasiJam: Int,
    @SerializedName("tanggal_mulai_sewa")
    val tanggalMulaiSewa: String,
    @SerializedName("tanggal_selesai_sewa")
    val tanggalSelesaiSewa: String,
    @SerializedName("harga_paket_saat_pesan")
    val hargaPaketSaatPesan: Double,
    val subtotal: Double,
    @SerializedName("status_pengembalian")
    val statusPengembalian: String? = null,
    @SerializedName("tanggal_pengembalian_aktual")
    val tanggalPengembalianAktual: String? = null
)

data class UpdateRentalStatusRequest(
    @SerializedName("status_pesanan")
    val statusPesanan: String? = null,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String? = null
)

data class RentalData(
    @SerializedName("id_rental")
    val idRental: Int,
    @SerializedName("nama_pelanggan")
    val namaPelanggan: String? = null,
    @SerializedName("email_pelanggan")
    val emailPelanggan: String? = null,
    @SerializedName("tanggal_pemesanan")
    val tanggalPemesanan: String,
    @SerializedName("nama_penerima")
    val namaPenerima: String,
    @SerializedName("no_telepon_penerima")
    val noTeleponPenerima: String,
    @SerializedName("alamat_pengantaran")
    val alamatPengantaran: String,
    @SerializedName("ongkos_kirim")
    val ongkosKirim: Double = 0.0,
    @SerializedName("total_harga")
    val totalHarga: Double = 0.0,
    @SerializedName("status_pesanan")
    val statusPesanan: String,
    @SerializedName("status_pengiriman")
    val statusPengiriman: String,
    val catatan: String? = null,
    val detail: List<RentalDetailItem> = emptyList()
)
