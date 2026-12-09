package com.example.ucp2pam_0035.apiservice

import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.modeldata.RequestHewan
import com.example.ucp2pam_0035.modeldata.RequestLogin
import com.example.ucp2pam_0035.modeldata.RequestRegister
import com.example.ucp2pam_0035.modeldata.ResponseApi
import com.example.ucp2pam_0035.modeldata.ResponseLogin
import com.example.ucp2pam_0035.modeldata.ResponsePesan
import com.example.ucp2pam_0035.modeldata.ResponseRegister
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Setiap fungsi di bawah mewakili satu endpoint REST di backend
interface ServiceApiTernak {
    // Endpoint autentikasi
    @POST("auth/register")
    suspend fun register(@Body request: RequestRegister): ResponseRegister

    @POST("auth/login")
    suspend fun login(@Body request: RequestLogin): ResponseLogin

    // Endpoint data hewan, butuh token yang ditambahkan otomatis oleh AuthInterceptor
    @GET("hewan")
    suspend fun getHewan(): ResponseApi<List<Hewan>>

    @GET("hewan/{id}")
    suspend fun getSatuHewan(@Path("id") id: Int): ResponseApi<Hewan>

    @POST("hewan")
    suspend fun postHewan(@Body request: RequestHewan): ResponseApi<Hewan>

    @PUT("hewan/{id}")
    suspend fun editHewan(@Path("id") id: Int, @Body request: RequestHewan): ResponseApi<Hewan>

    @DELETE("hewan/{id}")
    suspend fun hapusHewan(@Path("id") id: Int): ResponsePesan
}
