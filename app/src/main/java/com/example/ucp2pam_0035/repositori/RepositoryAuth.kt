package com.example.ucp2pam_0035.repositori

import com.example.ucp2pam_0035.apiservice.ServiceApiTernak
import com.example.ucp2pam_0035.modeldata.RequestLogin
import com.example.ucp2pam_0035.modeldata.RequestRegister
import com.example.ucp2pam_0035.modeldata.ResponseRegister
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Kontrak fungsi akun yang dipakai oleh ViewModel
interface RepositoryAuth {
    val statusLogin: Flow<Boolean>
    val username: Flow<String?>
    suspend fun register(request: RequestRegister): ResponseRegister
    suspend fun login(email: String, password: String)
    suspend fun logout()
}

// Implementasi RepositoryAuth yang memanggil backend lewat Retrofit
class JaringanRepositoryAuth(
    private val serviceApiTernak: ServiceApiTernak,
    private val preferensiSesi: PreferensiSesi
) : RepositoryAuth {
    override val statusLogin: Flow<Boolean> = preferensiSesi.token.map { !it.isNullOrBlank() }
    override val username: Flow<String?> = preferensiSesi.username

    override suspend fun register(request: RequestRegister): ResponseRegister =
        serviceApiTernak.register(request)

    override suspend fun login(email: String, password: String) {
        val response = serviceApiTernak.login(RequestLogin(email, password))
        preferensiSesi.simpanSesi(response.token, response.user?.username.orEmpty())
    }

    override suspend fun logout() = preferensiSesi.hapusSesi()
}
