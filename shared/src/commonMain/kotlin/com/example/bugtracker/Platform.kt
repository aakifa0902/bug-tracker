package com.example.bugtracker

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform