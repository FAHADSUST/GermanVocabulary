package com.studio49.magoosh1000word.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studio49.magoosh1000word.data.AppDatabase
import com.studio49.magoosh1000word.data.Word
import com.studio49.magoosh1000word.data.WordRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOrder { TitleAsc, TitleDesc, Id }

data class WordUiState(
    val query: String = "",
    val sortOrder: SortOrder = SortOrder.TitleAsc,
    val words: List<Word> = emptyList(),
    val filtered: List<Word> = emptyList(),
    val loading: Boolean = true
)

class WordViewModel(private val repository: WordRepository) : ViewModel() {

    private val mutableState = MutableStateFlow(WordUiState())
    val uiState: StateFlow<WordUiState> = mutableState

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
            repository.words.collect { items ->
                mutableState.update { state ->
                    applyFilters(state.copy(words = items, loading = false))
                }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        mutableState.update { state -> applyFilters(state.copy(query = newQuery)) }
    }

    fun onSortChange(order: SortOrder) {
        mutableState.update { state -> applyFilters(state.copy(sortOrder = order)) }
    }

    private fun applyFilters(state: WordUiState): WordUiState {
        val filtered = state.words
            .filter { word ->
                val q = state.query.trim()
                if (q.isEmpty()) return@filter true
                word.title.contains(q, ignoreCase = true) ||
                        word.meaning.contains(q, ignoreCase = true) ||
                        word.synonyms.any { it.contains(q, ignoreCase = true) }
            }
            .let { list ->
                when (state.sortOrder) {
                    SortOrder.TitleAsc -> list.sortedBy { it.title.lowercase() }
                    SortOrder.TitleDesc -> list.sortedByDescending { it.title.lowercase() }
                    SortOrder.Id -> list.sortedBy { it.id }
                }
            }

        return state.copy(filtered = filtered)
    }

    companion object {
        fun factory(appContext: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.create(appContext)
                    val repository = WordRepository(appContext, database)
                    return WordViewModel(repository) as T
                }
            }
    }
}

