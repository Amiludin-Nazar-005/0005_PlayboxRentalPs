package com.example.playboxrental.data.remote

import com.example.playboxrental.data.model.AdminGameItem
import com.example.playboxrental.data.model.ApiResponse
import com.example.playboxrental.data.model.ConsoleItem
import com.example.playboxrental.data.model.ConsoleUnit
import com.example.playboxrental.data.model.CreateRentalRequest
import com.example.playboxrental.data.model.CreateRentalResponseData
import com.example.playboxrental.data.model.GameItem
import com.example.playboxrental.data.model.GameRequest
import com.example.playboxrental.data.model.LoginRequest
import com.example.playboxrental.data.model.PackageItem
import com.example.playboxrental.data.model.PackageRequest
import com.example.playboxrental.data.model.RegisterRequest
import com.example.playboxrental.data.model.RentalListResponse
import com.example.playboxrental.data.model.UnitAvailabilityResponse
import com.example.playboxrental.data.model.UnitRequest
import com.example.playboxrental.data.model.UpdateRentalStatusRequest
import com.example.playboxrental.data.model.UserData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // Auth
    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<UserData>>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<UserData>>

    @GET("auth/profile")
    suspend fun getProfile(): Response<ApiResponse<UserData>>

    // Consoles
    @GET("consoles")
    suspend fun getConsoles(): Response<ApiResponse<List<ConsoleItem>>>

    // Packages (Pelanggan & Admin)
    @GET("packages")
    suspend fun getPackages(): Response<ApiResponse<List<PackageItem>>>

    @GET("packages/all")
    suspend fun getAllPackagesAdmin(): Response<ApiResponse<List<PackageItem>>>

    @POST("packages")
    suspend fun createPackage(
        @Body request: PackageRequest
    ): Response<ApiResponse<PackageItem>>

    @PUT("packages/{id}")
    suspend fun updatePackage(
        @Path("id") idPackage: Int,
        @Body request: PackageRequest
    ): Response<ApiResponse<PackageItem>>

    @DELETE("packages/{id}")
    suspend fun deletePackage(
        @Path("id") idPackage: Int
    ): Response<ApiResponse<Unit>>

    // Games (Pelanggan & Admin)
    @GET("games/console/{id_console}")
    suspend fun getGamesByConsole(
        @Path("id_console") idConsole: Int
    ): Response<ApiResponse<List<GameItem>>>

    @GET("games")
    suspend fun getAllGamesAdmin(): Response<ApiResponse<List<AdminGameItem>>>

    @POST("games")
    suspend fun createGame(
        @Body request: GameRequest
    ): Response<ApiResponse<AdminGameItem>>

    @PUT("games/{id}")
    suspend fun updateGame(
        @Path("id") idGame: Int,
        @Body request: GameRequest
    ): Response<ApiResponse<Unit>>

    @DELETE("games/{id}")
    suspend fun deleteGame(
        @Path("id") idGame: Int
    ): Response<ApiResponse<Unit>>

    // Units (Pelanggan & Admin)
    @GET("units")
    suspend fun getUnits(): Response<ApiResponse<List<ConsoleUnit>>>

    @GET("units/availability")
    suspend fun checkUnitAvailability(
        @Query("mulai") mulai: String,
        @Query("selesai") selesai: String
    ): Response<UnitAvailabilityResponse>

    @POST("units")
    suspend fun createUnit(
        @Body request: UnitRequest
    ): Response<ApiResponse<ConsoleUnit>>

    @PUT("units/{id}")
    suspend fun updateUnit(
        @Path("id") idUnit: Int,
        @Body request: UnitRequest
    ): Response<ApiResponse<ConsoleUnit>>

    @DELETE("units/{id}")
    suspend fun deleteUnit(
        @Path("id") idUnit: Int
    ): Response<ApiResponse<Unit>>

    // Rentals (Pelanggan & Admin)
    @POST("rentals")
    suspend fun createRental(
        @Body request: CreateRentalRequest
    ): Response<ApiResponse<CreateRentalResponseData>>

    @GET("rentals/my-rentals")
    suspend fun getMyRentals(): Response<RentalListResponse>

    @GET("rentals")
    suspend fun getAllRentalsAdmin(): Response<RentalListResponse>

    @PATCH("rentals/{id}/status")
    suspend fun updateRentalStatus(
        @Path("id") idRental: Int,
        @Body request: UpdateRentalStatusRequest
    ): Response<ApiResponse<Any>>

    @PATCH("rentals/{id}/details/{id_detail}/return")
    suspend fun confirmUnitReturn(
        @Path("id") idRental: Int,
        @Path("id_detail") idDetail: Int
    ): Response<ApiResponse<Unit>>
}
