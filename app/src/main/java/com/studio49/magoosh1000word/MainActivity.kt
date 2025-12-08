package com.studio49.magoosh1000word

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.studio49.magoosh1000word.ui.WordApp
import com.studio49.magoosh1000word.ui.WordViewModel
import com.studio49.magoosh1000word.ui.theme.GermanWordTheme

class MainActivity : ComponentActivity() {

    private val viewModel: WordViewModel by viewModels {
        WordViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GermanWordTheme {
                WordApp(viewModel)
            }
        }
    }
}

