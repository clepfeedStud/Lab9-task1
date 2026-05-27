package com.example.task1

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform