package com.studio49.magoosh1000word.data

import android.content.Context
import androidx.annotation.RawRes
import com.google.gson.Gson
import com.studio49.magoosh1000word.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

class WordRepository(
    private val appContext: Context,
    private val database: AppDatabase,
    private val gson: Gson = Gson()
) {

    val words: Flow<List<Word>> =
        database.wordDao().observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (database.wordDao().count() > 0) return@withContext

        val basicSet = loadWordSet(R.raw.basic_mag)
        val advanceSet = loadWordSet(R.raw.advance_mag)
        val jsonWords = loadWordJson(R.raw.gre_word_list_with_syn_antyn)

        val entities = jsonWords.map { word ->
            val level = determineLevel(word.title, basicSet, advanceSet)
            word.toEntity(level)
        }

        database.wordDao().insertAll(entities)
    }

    private fun determineLevel(title: String, basic: Set<String>, advance: Set<String>): Int {
        val key = title.split(" ").firstOrNull()?.lowercase(Locale.US)?.trim() ?: ""
        return when {
            basic.contains(key) -> 1
            advance.contains(key) -> 2
            else -> 0
        }
    }

    private fun loadWordSet(@RawRes resId: Int): Set<String> {
        return readLines(resId)
            .filter { it.contains(":") }
            .map { line -> line.substringBefore(":").trim().split(" ").firstOrNull()?.lowercase(Locale.US)?.trim() }
            .filterNotNull()
            .toSet()
    }

    private fun loadWordJson(@RawRes resId: Int): List<WordJson> {
        val text = readText(resId)
        return gson.fromJson(text, Array<WordJson>::class.java)?.toList() ?: emptyList()
    }

    private fun readText(@RawRes resId: Int): String {
        appContext.resources.openRawResource(resId).use { input ->
            return input.bufferedReader().readText()
        }
    }

    private fun readLines(@RawRes resId: Int): List<String> {
        val lines = mutableListOf<String>()
        appContext.resources.openRawResource(resId).use { input ->
            BufferedReader(InputStreamReader(input)).use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    lines.add(line)
                    line = reader.readLine()
                }
            }
        }
        return lines
    }
}

