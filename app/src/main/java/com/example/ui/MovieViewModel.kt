package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChatHistory
import com.example.data.MovieRecap
import com.example.data.MovieRepository
import com.example.data.PreloadedData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MovieViewModel(private val repository: MovieRepository) : ViewModel() {

    // Seeding trigger State
    private val _dbSeeded = MutableStateFlow(false)

    // Raw recaps from Room
    val allRecaps: StateFlow<List<MovieRecap>> = repository.allRecaps
        .onEach { list ->
            // If DB is empty, seed it with rich preloaded movie recaps
            if (list.isEmpty() && !_dbSeeded.value) {
                _dbSeeded.value = true
                viewModelScope.launch {
                    repository.insertInitialRecaps(PreloadedData.recaps)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Search and filter StateFlows
    val searchQuery = MutableStateFlow("")
    val selectedGenre = MutableStateFlow("All")

    // Filtered recaps flow
    val filteredRecaps: StateFlow<List<MovieRecap>> = combine(allRecaps, searchQuery, selectedGenre) { recaps, query, genre ->
        recaps.filter { recap ->
            val matchesQuery = recap.title.contains(query, ignoreCase = true) || 
                               recap.originalTitle.contains(query, ignoreCase = true) || 
                               recap.genre.contains(query, ignoreCase = true)
            val matchesGenre = genre == "All" || recap.genre.equals(genre, ignoreCase = true)
            matchesQuery && matchesGenre
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Selected movie details state
    private val _selectedRecapId = MutableStateFlow<String?>(null)
    val selectedRecap: StateFlow<MovieRecap?> = _selectedRecapId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getRecapById(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Chat with Gemini about the selected movie
    val chatHistory: StateFlow<List<ChatHistory>> = _selectedRecapId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getChatHistory(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    var isChatLoading by mutableStateOf(false)
        private set

    var isAnalyzing by mutableStateOf(false)
        private set

    var analysisText by mutableStateOf("")
        private set

    fun selectRecap(recapId: String?) {
        _selectedRecapId.value = recapId
        analysisText = "" // Reset analysis when switching movies
    }

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setSelectedGenre(genre: String) {
        selectedGenre.value = genre
    }

    fun toggleFavorite(recap: MovieRecap) {
        viewModelScope.launch {
            repository.updateRecap(recap.copy(isFavorite = !recap.isFavorite))
        }
    }

    fun toggleWatchlist(recap: MovieRecap) {
        viewModelScope.launch {
            repository.updateRecap(recap.copy(isInWatchlist = !recap.isInWatchlist))
        }
    }

    fun saveUserNoteAndRating(recap: MovieRecap, note: String, rating: Float) {
        viewModelScope.launch {
            repository.updateRecap(recap.copy(userNote = note, userRating = rating))
        }
    }

    fun sendChatMessage(recapId: String, movieTitle: String, messageText: String) {
        if (messageText.isBlank()) return
        
        viewModelScope.launch {
            // Save user message
            val userChat = ChatHistory(movieId = recapId, sender = "user", message = messageText)
            repository.insertChatMessage(userChat)

            isChatLoading = true
            
            // Get current history to pass as context
            val currentHistory = chatHistory.value
            
            // Ask Gemini
            val reply = repository.askGemini(recapId, movieTitle, messageText, currentHistory)
            
            // Save Gemini reply
            val geminiChat = ChatHistory(movieId = recapId, sender = "gemini", message = reply)
            repository.insertChatMessage(geminiChat)
            
            isChatLoading = false
        }
    }

    fun analyzeRecap(recap: MovieRecap) {
        if (analysisText.isNotEmpty()) return // Already analyzed
        
        viewModelScope.launch {
            isAnalyzing = true
            val analysis = repository.analyzeMovieRecap(recap.title, recap.fullRecap)
            analysisText = analysis
            isAnalyzing = false
        }
    }

    fun clearChat(recapId: String) {
        viewModelScope.launch {
            repository.clearChatHistory(recapId)
        }
    }
}
