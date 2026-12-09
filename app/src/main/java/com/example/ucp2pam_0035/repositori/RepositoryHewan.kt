package com.example.ucp2pam_0035.repositori

import com.example.ucp2pam_0035.apiservice.ServiceApiTernak
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.modeldata.RequestHewan

// Kontrak fungsi data hewan yang dipakai oleh ViewModel
interface RepositoryHewan {
    suspend fun getHewan(): List<Hewan>
    suspend fun getSatuHewan(id: Int): Hewan?
    suspend fun postHewan(request: RequestHewan): Hewan?
    suspend fun editHewan(id: Int, request: RequestHewan): Hewan?
    suspend fun hapusHewan(id: Int)
}

// Implementasi RepositoryHewan yang memanggil backend lewat Retrofit
class JaringanRepositoryHewan(
    private val serviceApiTernak: ServiceApiTernak
) : RepositoryHewan {
    override suspend fun getHewan(): List<Hewan> =
        serviceApiTernak.getHewan().data.orEmpty()

    override suspend fun getSatuHewan(id: Int): Hewan? =
        serviceApiTernak.getSatuHewan(id).data

    override suspend fun postHewan(request: RequestHewan): Hewan? =
        serviceApiTernak.postHewan(request).data

    override suspend fun editHewan(id: Int, request: RequestHewan): Hewan? =
        serviceApiTernak.editHewan(id, request).data

    override suspend fun hapusHewan(id: Int) {
        serviceApiTernak.hapusHewan(id)
    }
}
