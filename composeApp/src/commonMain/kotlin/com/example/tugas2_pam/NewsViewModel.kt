package com.example.tugas2_pam  // Sesuaikan dengan package kamu

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class NewsViewModel(private val coroutineScope: CoroutineScope) {
    // 4. StateFlow untuk menyimpan jumlah berita yang sudah dibaca
    private val _readCount = MutableStateFlow(0)
    val readCount: StateFlow<Int> = _readCount.asStateFlow()

    private val _allNews = MutableStateFlow<List<News>>(emptyList())
    private val _selectedCategory = MutableStateFlow("Semua")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf("Semua", "Sosial", "Pendidikan", "Politik")

    private val _detailNews = MutableStateFlow<String?>(null)
    val detailNews: StateFlow<String?> = _detailNews.asStateFlow()

    // 2. Filter berita berdasarkan kategori tertentu (menggabungkan list berita dan filter yang aktif)
    val displayedNews = combine(_allNews, _selectedCategory) { newsList, category ->
        if (category == "Semua") {
            newsList
        } else {
            newsList.filter { it.category == category }
        }
    }.stateIn(coroutineScope, SharingStarted.WhileSubscribed(), emptyList())

    init {
        startNewsSimulation()
    }

    private fun startNewsSimulation() {
        // 1. Flow yang mensimulasikan data berita baru setiap 2 detik
        val newsFlow = flow {
            var id = 1
            while (true) {
                delay(2000)
                val category = categories.drop(1).random() // Pilih kategori acak selain "Semua"
                emit(News(id = id, rawTitle = "Berita Terbaru #$id", category = category))
                id++
            }
        }

        coroutineScope.launch {
            newsFlow
                // 3. Transform data menjadi format yang ditampilkan
                .map { news ->
                    news.copy(formattedTitle = "[${news.category.uppercase()}] ${news.rawTitle} - Berita Terbaru!")
                }
                .collect { formattedNews ->
                    _allNews.update { currentList ->
                        // Tambahkan berita baru ke posisi paling atas
                        listOf(formattedNews) + currentList
                    }
                }
        }
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    // 5. Coroutines untuk mengambil detail berita secara async (menggunakan async/await)
    fun readNews(news: News) {
        _readCount.value += 1
        coroutineScope.launch {
            _detailNews.value = "Fetch data ${news.formattedTitle}..."

            // Simulasi async fetch detail
            val detailDeferred = async { fetchDetailAsync(news.id) }
            _detailNews.value = detailDeferred.await()
        }
    }

    fun closeDetail() {
        _detailNews.value = null
    }

    private suspend fun fetchDetailAsync(newsId: Int): String {
        delay(1500) // Simulasi network delay
        return "konten ini berisi detail berita dengan ID $newsId. Berita ini diambil menggunakan operasi async pada coroutine."
    }
}