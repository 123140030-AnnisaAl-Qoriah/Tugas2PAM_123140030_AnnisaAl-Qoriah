package com.example.tugas2_pam

data class News(
    val id: Int,
    val rawTitle: String,
    val category: String,
    val formattedTitle: String = ""
)
