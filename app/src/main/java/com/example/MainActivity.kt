package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.AppDatabase
import com.example.data.MovieRepository
import com.example.ui.MovieRecapApp
import com.example.ui.MovieViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize local Room Database, Repository, and ViewModel
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = MovieRepository(database.movieDao())
        val viewModel = MovieViewModel(repository)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MovieRecapApp(viewModel)
            }
        }
    }
}
