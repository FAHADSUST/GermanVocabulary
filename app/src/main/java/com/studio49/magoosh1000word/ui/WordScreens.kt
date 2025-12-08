package com.studio49.magoosh1000word.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.studio49.magoosh1000word.data.Word

@Composable
fun WordApp(viewModel: WordViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "German 2000 Word",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            TextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search word or meaning") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortChip(
                    text = "A → Z",
                    selected = state.sortOrder == SortOrder.TitleAsc,
                    onClick = { viewModel.onSortChange(SortOrder.TitleAsc) }
                )
                SortChip(
                    text = "Z → A",
                    selected = state.sortOrder == SortOrder.TitleDesc,
                    onClick = { viewModel.onSortChange(SortOrder.TitleDesc) }
                )
                SortChip(
                    text = "By ID",
                    selected = state.sortOrder == SortOrder.Id,
                    onClick = { viewModel.onSortChange(SortOrder.Id) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (state.loading) {
                Text("Loading words...", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.filtered, key = { it.id }) { word ->
                        WordCard(word)
                    }
                }
            }
        }
    }
}

@Composable
private fun SortChip(text: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) }
    )
}

@Composable
private fun WordCard(word: Word) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = word.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = word.meaning, style = MaterialTheme.typography.bodyMedium)

            if (word.synonyms.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Synonyms: ${word.synonyms.joinToString()}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (word.antonyms.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Antonyms: ${word.antonyms.joinToString()}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

