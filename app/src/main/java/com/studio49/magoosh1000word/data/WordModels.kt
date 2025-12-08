package com.studio49.magoosh1000word.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

data class WordJson(
    @SerializedName("wordID") val wordId: Int = 0,
    val title: String = "",
    val meaning: String = "",
    @SerializedName("banglaMeaning") val banglaMeaning: String = "",
    val sentence: List<String>? = emptyList(),
    val mnemonic: List<String>? = emptyList(),
    val genres: String = "",
    val synonyms: List<String>? = emptyList(),
    val antonyms: List<String>? = emptyList(),
    @SerializedName("greSynonyms") val greSynonyms: List<String>? = emptyList()
)

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey val wordId: Int,
    val title: String,
    val meaning: String,
    val banglaMeaning: String,
    val sentence: String,
    val mnemonic: String,
    val genres: String,
    val synonyms: String,
    val antonyms: String,
    val greSynonyms: String,
    val level: Int
)

data class Word(
    val id: Int,
    val title: String,
    val meaning: String,
    val banglaMeaning: String,
    val sentence: List<String>,
    val mnemonic: List<String>,
    val genres: String,
    val synonyms: List<String>,
    val antonyms: List<String>,
    val greSynonyms: List<String>,
    val level: Int
)

private const val LIST_DELIMITER = "||"

fun WordJson.toEntity(levelOverride: Int = 0): WordEntity {
    return WordEntity(
        wordId = wordId,
        title = title,
        meaning = meaning,
        banglaMeaning = banglaMeaning,
        sentence = (sentence ?: emptyList()).joinToString(LIST_DELIMITER),
        mnemonic = (mnemonic ?: emptyList()).joinToString(LIST_DELIMITER),
        genres = genres,
        synonyms = (synonyms ?: emptyList()).joinToString(LIST_DELIMITER),
        antonyms = (antonyms ?: emptyList()).joinToString(LIST_DELIMITER),
        greSynonyms = (greSynonyms ?: emptyList()).joinToString(LIST_DELIMITER),
        level = levelOverride
    )
}

fun WordEntity.toDomain(): Word {
    return Word(
        id = wordId,
        title = title,
        meaning = meaning,
        banglaMeaning = banglaMeaning,
        sentence = sentence.toListField(),
        mnemonic = mnemonic.toListField(),
        genres = genres,
        synonyms = synonyms.toListField(),
        antonyms = antonyms.toListField(),
        greSynonyms = greSynonyms.toListField(),
        level = level
    )
}

private fun String.toListField(): List<String> =
    if (isBlank()) emptyList() else split(LIST_DELIMITER).map { it.trim() }.filter { it.isNotEmpty() }

