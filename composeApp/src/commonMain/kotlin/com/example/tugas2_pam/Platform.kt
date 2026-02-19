package com.example.tugas2_pam

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform