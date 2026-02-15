package com.ezberkolay.data

import android.content.Context
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class ContentRepository(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    fun loadVerses(): List<Verse> {
        val content = context.assets.open("quran_verses_tr_ar_sample.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(ListSerializer(Verse.serializer()), content)
    }

    fun loadHadiths(): List<Hadith> {
        val content = context.assets.open("tac_hadith_sample.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(ListSerializer(Hadith.serializer()), content)
    }
}
