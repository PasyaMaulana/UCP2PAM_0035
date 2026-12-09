package com.example.ucp2pam_0035.repositori

import android.app.Application
import android.content.Context
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.apiservice.ServiceApiTernak
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

// Daftar dependency yang bisa dipakai di seluruh aplikasi
interface ContainerApp {
    val repositoryAuth: RepositoryAuth
    val repositoryHewan: RepositoryHewan
}

// Implementasi container: menyiapkan OkHttp, Retrofit, dan repository
class DefaultContainerApp(context: Context) : ContainerApp {
    private val resources = context.resources

    // Base URL diatur di res/values/strings.xml (base_url)
    private val baseUrl = resources.getString(R.string.base_url)

    private val preferensiSesi = PreferensiSesi(context)

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
        redactHeader(resources.getString(R.string.header_authorization))
    }

    private val klien = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(preferensiSesi, resources))
        .addInterceptor(logging)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(klien)
        .addConverterFactory(
            json.asConverterFactory(resources.getString(R.string.media_type_json).toMediaType())
        )
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoryAuth: RepositoryAuth by lazy {
        JaringanRepositoryAuth(retrofitService, preferensiSesi)
    }

    override val repositoryHewan: RepositoryHewan by lazy {
        JaringanRepositoryHewan(retrofitService)
    }
}

// Class Application yang membuat container saat aplikasi pertama kali berjalan
class AplikasiTernak : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
