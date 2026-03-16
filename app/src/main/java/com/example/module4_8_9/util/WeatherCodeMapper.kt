package com.example.module4_8_9.util

object WeatherCodeMapper {
    fun map(code: Int): String = when (code) {
        0 -> "Ясно"
        1, 2, 3 -> "Облачно"
        45, 48 -> "Туман"
        51, 53, 55, 56, 57 -> "Морось"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Дождь"
        71, 73, 75, 77, 85, 86 -> "Снег"
        95, 96, 99 -> "Гроза"
        else -> "Неизвестно"
    }
}