package com.ezberkolay

import com.ezberkolay.data.Hadith
import com.ezberkolay.data.Verse
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class ModelSerializationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun verseDeserialization_readsArabicAndTurkish() {
        val payload = """[{"surah":"Fatiha","ayah":1,"arabic":"A","turkish":"T"}]"""
        val result = json.decodeFromString(ListSerializer(Verse.serializer()), payload)

        assertEquals(1, result.size)
        assertEquals("Fatiha", result.first().surah)
        assertEquals("T", result.first().turkish)
    }

    @Test
    fun hadithDeserialization_readsSourceAndText() {
        val payload = """[{"source":"Tac","chapter":"İlim","textArabic":"A","textTurkish":"T"}]"""
        val result = json.decodeFromString(ListSerializer(Hadith.serializer()), payload)

        assertEquals("Tac", result.first().source)
        assertEquals("İlim", result.first().chapter)
    }
}
