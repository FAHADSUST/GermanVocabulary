package com.studio49.magoosh1000word.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.util.Locale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.studio49.magoosh1000word.data.Word

sealed class Screen(val route: String) {
    object WordList : Screen("word_list")
    object WordDetail : Screen("word_detail/{wordId}") {
        fun createRoute(wordId: Int) = "word_detail/$wordId"
    }
}

@Composable
fun WordApp(viewModel: WordViewModel) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Screen.WordList.route
    ) {
        composable(Screen.WordList.route) {
            WordListScreen(
                viewModel = viewModel,
                state = state,
                onWordClick = { word ->
                    navController.navigate(Screen.WordDetail.createRoute(word.id))
                }
            )
        }
        composable(Screen.WordDetail.route) { backStackEntry ->
            val wordId = backStackEntry.arguments?.getString("wordId")?.toIntOrNull()
            val word = state.words.find { it.id == wordId }
            if (word != null) {
                WordDetailScreen(
                    word = word,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun WordListScreen(
    viewModel: WordViewModel,
    state: WordUiState,
    onWordClick: (Word) -> Unit
) {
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
                        WordCard(word = word, onClick = { onWordClick(word) })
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
private fun WordCard(word: Word, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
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

@Composable
fun WordDetailScreen(word: Word, onBackClick: () -> Unit) {
    val ttsManager = rememberTtsManager()
    
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.padding(8.dp))
                Text(
                    text = word.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Word Title with TTS button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = word.title,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        ttsManager.speak(word.title, Locale.GERMAN)
                    }
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "Pronounce word",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Level Badge
            if (word.level > 0) {
                val levelText = when (word.level) {
                    1 -> "Basic"
                    2 -> "Advanced"
                    else -> "Level $word.level"
                }
                Card(
                    modifier = Modifier.padding(bottom = 16.dp),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Text(
                        text = levelText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 16.dp))

            // Meaning with TTS button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("Meaning", modifier = Modifier.weight(1f))
                IconButton(
                    onClick = {
                        ttsManager.speak(word.meaning, Locale.ENGLISH)
                    }
                ) {
                    Icon(
                        Icons.Default.VolumeUp,
                        contentDescription = "Read meaning",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = word.meaning,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Bangla Meaning
            if (word.banglaMeaning.isNotEmpty()) {
                SectionTitle("Bangla Meaning")
                Text(
                    text = word.banglaMeaning,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Sentences
            if (word.sentence.isNotEmpty()) {
                SectionTitle("Sentences")
                word.sentence.forEach { sentence ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sentence,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(12.dp)
                            )
                            IconButton(
                                onClick = {
                                    ttsManager.speak(sentence, Locale.GERMAN)
                                }
                            ) {
                                Icon(
                                    Icons.Default.VolumeUp,
                                    contentDescription = "Read sentence",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Mnemonics
            if (word.mnemonic.isNotEmpty()) {
                SectionTitle("Mnemonics")
                word.mnemonic.forEach { mnemonic ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Text(
                            text = mnemonic,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            // Synonyms
            if (word.synonyms.isNotEmpty()) {
                SectionTitle("Synonyms")
                Text(
                    text = word.synonyms.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Antonyms
            if (word.antonyms.isNotEmpty()) {
                SectionTitle("Antonyms")
                Text(
                    text = word.antonyms.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // GRE Synonyms
            if (word.greSynonyms.isNotEmpty()) {
                SectionTitle("GRE Synonyms")
                Text(
                    text = word.greSynonyms.joinToString(", "),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Genres
            if (word.genres.isNotEmpty()) {
                SectionTitle("Category")
                Text(
                    text = word.genres,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(bottom = 8.dp, top = 8.dp)
    )
}

