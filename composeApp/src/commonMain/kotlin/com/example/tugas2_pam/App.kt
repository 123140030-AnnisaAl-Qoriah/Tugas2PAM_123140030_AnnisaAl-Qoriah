package com.example.tugas2_pam

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

// Import komponen Material 3
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- PALET WARNA PASTEL ---
val PastelBackground = Color(0xFFFDFBF7) // Warna cream/off-white yang sangat lembut
val PastelBlue = Color(0xFFAEC6CF)       // Biru pastel untuk elemen sekunder
val PastelPeach = Color(0xFFFFDAC1)      // Peach pastel untuk tombol aktif
val PastelGray = Color(0xFFE2E2DF)       // Abu-abu lembut untuk tombol inaktif
val TextDark = Color(0xFF4A4A4A)         // Abu-abu gelap agar tidak terlalu kontras seperti warna hitam murni
val TextLight = Color(0xFF8A8A8A)        // Untuk teks sekunder

// --- FONT FAMILY ---
// Catatan: Sementara kita gunakan SansSerif bawaan agar aplikasi tidak error saat di-run.
// Untuk benar-benar menggunakan Poppins, lihat instruksi di bawah kode ini.
val Poppins = FontFamily.SansSerif

@Composable
fun App() {
    MaterialTheme {
        val scope = rememberCoroutineScope()
        val viewModel = remember { NewsViewModel(scope) }

        val newsList by viewModel.displayedNews.collectAsState()
        val readCount by viewModel.readCount.collectAsState()
        val selectedCategory by viewModel.selectedCategory.collectAsState()
        val detailNews by viewModel.detailNews.collectAsState()

        Box(modifier = Modifier.fillMaxSize().background(PastelBackground)) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

                // Header & Hitungan Baca
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Portal Berita",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = Poppins,
                        color = TextDark
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PastelBlue),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "Total Dibaca: $readCount",
                            color = TextDark,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = Poppins,
                            fontSize = 14.sp
                        )
                    }
                }

                // Filter Kategori Horizontal
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    items(viewModel.categories) { category ->
                        val isSelected = category == selectedCategory
                        Button(
                            onClick = { viewModel.selectCategory(category) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) PastelPeach else PastelGray,
                                contentColor = TextDark
                            ),
                            shape = RoundedCornerShape(24.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
                        ) {
                            Text(
                                text = category,
                                fontFamily = Poppins,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                // List Berita dengan Animasi Pemasukan
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(newsList, key = { it.id }) { news ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .clickable { viewModel.readNews(news) },
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = news.formattedTitle,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = Poppins,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Klik untuk membaca selengkapnya...",
                                    fontSize = 13.sp,
                                    fontFamily = Poppins,
                                    color = TextLight
                                )
                            }
                        }
                    }
                }
            }

            // Pop-up/Dialog Animasi untuk Detail Berita
            AnimatedVisibility(
                visible = detailNews != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .padding(bottom = 16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Detail Berita",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            fontFamily = Poppins,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = detailNews ?: "",
                            fontFamily = Poppins,
                            color = TextDark,
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { viewModel.closeDetail() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PastelBlue, contentColor = TextDark),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Tutup",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}