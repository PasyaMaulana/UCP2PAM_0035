package com.example.ucp2pam_0035

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.ucp2pam_0035.ui.theme.UCP2PAM_0035Theme
import com.example.ucp2pam_0035.uicontroller.TernakApp

// Satu-satunya Activity di aplikasi, semua halaman dibuat dengan Jetpack Compose
class MainActivity : ComponentActivity() {
    private val izinJaringanLokal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mintaIzinJaringanLokal()
        enableEdgeToEdge()
        setContent {
            UCP2PAM_0035Theme {
                TernakApp()
            }
        }
    }

    // Mulai Android 17 (API 37), izin akses jaringan lokal wajib diminta saat aplikasi berjalan.
    // Tanpa izin ini koneksi ke backend lokal (10.0.2.2 atau IP LAN) diblokir sehingga timeout.
    private fun mintaIzinJaringanLokal() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return
        val izin = getString(R.string.izin_jaringan_lokal)
        if (ContextCompat.checkSelfPermission(this, izin) != PackageManager.PERMISSION_GRANTED) {
            izinJaringanLokal.launch(izin)
        }
    }
}
