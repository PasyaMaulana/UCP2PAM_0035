package com.example.ucp2pam_0035.repositori

import android.content.res.Resources
import com.example.ucp2pam_0035.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Menambahkan header Authorization berisi token Bearer ke setiap request.
// Jika backend membalas 401 atau 403 (token tidak ada atau kedaluwarsa) pada endpoint
// selain auth, sesi dihapus sehingga aplikasi kembali ke halaman login.
// Interceptor berjalan di thread OkHttp, bukan main thread, jadi runBlocking aman dipakai.
class AuthInterceptor(
    private val preferensiSesi: PreferensiSesi,
    resources: Resources
) : Interceptor {
    private val headerAuthorization = resources.getString(R.string.header_authorization)
    private val formatBearer = resources.getString(R.string.format_bearer)
    private val pathAuth = resources.getString(R.string.path_auth)
    private val kodeSesiHabis = setOf(
        resources.getInteger(R.integer.http_unauthorized),
        resources.getInteger(R.integer.http_forbidden)
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { preferensiSesi.token.first() }

        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) header(headerAuthorization, formatBearer.format(token))
        }.build()

        val response = chain.proceed(request)

        val endpointAuth = request.url.encodedPath.contains(pathAuth)
        if (!endpointAuth && response.code in kodeSesiHabis) {
            runBlocking { preferensiSesi.hapusSesi() }
        }
        return response
    }
}
