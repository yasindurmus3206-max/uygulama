package com.ezberkolay.data

import kotlinx.serialization.Serializable

@Serializable
data class Verse(
    val surah: String,
    val ayah: Int,
    val arabic: String,
    val turkish: String
)

@Serializable
data class Hadith(
    val source: String,
    val chapter: String,
    val textArabic: String,
    val textTurkish: String
)

enum class StudyType { VERSE, HADITH }
