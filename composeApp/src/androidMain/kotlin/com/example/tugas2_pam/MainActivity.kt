package com.example.tugas2_pam // Sesuaikan dengan struktur package androidMain kamu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

// PASTIKAN import ini disesuaikan dengan package tempat fungsi App() berada di commonMain
import com.example.tugas2_pam.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mengaktifkan tampilan layar penuh untuk UI Android yang lebih modern
        enableEdgeToEdge()

        setContent {
            // Memanggil UI utama dari commonMain
            App()
        }
    }
}

// Fungsi tambahan agar UI bisa di-preview langsung di Android Studio
@Preview(showBackground = true)
@Composable
fun AppAndroidPreview() {
    App()
}