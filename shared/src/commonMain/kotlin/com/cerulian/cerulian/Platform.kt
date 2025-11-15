package com.cerulian.cerulian

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform