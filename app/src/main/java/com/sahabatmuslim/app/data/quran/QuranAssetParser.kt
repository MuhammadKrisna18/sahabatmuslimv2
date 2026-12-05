package com.sahabatmuslim.app.data.quran

import android.content.Context
import android.util.JsonReader
import com.sahabatmuslim.app.data.local.AyahEntity
import com.sahabatmuslim.app.data.local.SurahEntity
import java.io.InputStreamReader

class QuranAssetParser(
    private val context: Context
) {
    fun parse(): ParsedQuran {
        val surahs = mutableListOf<SurahEntity>()
        val ayahs = mutableListOf<AyahEntity>()

        context.assets.open(ASSET_FILE_NAME).use { inputStream ->
            JsonReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                reader.beginArray()
                while (reader.hasNext()) {
                    readSurahObject(reader, surahs, ayahs)
                }
                reader.endArray()
            }
        }

        return ParsedQuran(surahs = surahs, ayahs = ayahs)
    }

    private fun readSurahObject(
        reader: JsonReader,
        surahs: MutableList<SurahEntity>,
        ayahs: MutableList<AyahEntity>
    ) {
        var number = 0
        var name = ""
        var arabicName = ""
        var translationName = ""
        var revelationType = ""
        val surahAyahs = mutableListOf<AyahEntity>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "num" -> number = reader.nextInt()
                "name" -> name = reader.nextString()
                "arName" -> arabicName = reader.nextString()
                "trName" -> translationName = reader.nextString()
                "rev" -> revelationType = reader.nextString()
                "ayahs" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        surahAyahs.add(readAyahObject(reader, number))
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        surahs.add(
            SurahEntity(
                number = number,
                name = name,
                arabicName = arabicName,
                translationName = translationName,
                revelationType = revelationType,
                ayahCount = surahAyahs.size
            )
        )
        ayahs.addAll(surahAyahs)
    }

    private fun readAyahObject(reader: JsonReader, surahNumber: Int): AyahEntity {
        var ayahNumber = 0
        var arabicText = ""
        var indonesianTranslation = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "n" -> ayahNumber = reader.nextInt()
                "ar" -> arabicText = reader.nextString()
                "id" -> indonesianTranslation = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return AyahEntity(
            surahNumber = surahNumber,
            ayahNumber = ayahNumber,
            arabicText = arabicText,
            indonesianTranslation = indonesianTranslation
        )
    }

    companion object {
        private const val ASSET_FILE_NAME = "quran_full.json"
    }
}

data class ParsedQuran(
    val surahs: List<SurahEntity>,
    val ayahs: List<AyahEntity>
)
