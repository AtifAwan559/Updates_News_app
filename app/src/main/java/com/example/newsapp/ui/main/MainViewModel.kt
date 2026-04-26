package com.example.newsapp.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import com.example.newsapp.utils.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiEvent {
    data class ShowError(val message: String) : UiEvent()
    data class ShowMessage(val message: String) : UiEvent()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: NewsRepository,
    val sessionManager: SessionManager
) : ViewModel() {

    // ─── One-time UI Events ─────────────────────────────────────
    private val _uiEvent = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    // ─── Auth State ─────────────────────────────────────────────
    val isAdmin: StateFlow<Boolean> = sessionManager.currentUser
        .map { sessionManager.isAdmin() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // ─── Search with Debounce ───────────────────────────────────
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Article>> = _searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                repository.searchArticles(query)
                    .catch { e ->
                        _uiEvent.send(UiEvent.ShowError("Search failed: ${e.localizedMessage}"))
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Content Streams ────────────────────────────────────────
    val headlines: StateFlow<List<Article>> = repository.getHeadlines()
        .catch { e -> emitError("headlines", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trending: StateFlow<List<Article>> = repository.getTrending()
        .catch { e -> emitError("trending", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val worldNews: StateFlow<List<Article>> = repository.getArticlesByCategory("World")
        .catch { e -> emitError("world news", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val technology: StateFlow<List<Article>> = repository.getArticlesByCategory("Technology")
        .catch { e -> emitError("technology", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val opinion: StateFlow<List<Article>> = repository.getArticlesByCategory("Opinion")
        .catch { e -> emitError("opinion", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<Article>> = repository.getBookmarks()
        .catch { e -> emitError("bookmarks", e) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Derived: Unified Article List ──────────────────────────
    val allArticles: StateFlow<List<Article>> = combine(
        headlines, worldNews, technology, opinion, trending
    ) { arrays -> arrays.flatMap { it } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Actions ────────────────────────────────────────────────
    fun onSearch(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun toggleBookmark(articleId: String) {
        viewModelScope.launch {
            runCatching { repository.toggleBookmark(articleId) }
                .onFailure { e ->
                    _uiEvent.send(UiEvent.ShowError("Bookmark failed: ${e.localizedMessage}"))
                }
        }
    }

    fun addArticle(article: Article) {
        requireAdmin {
            viewModelScope.launch {
                runCatching { repository.addArticle(article) }
                    .onSuccess { _uiEvent.send(UiEvent.ShowMessage("Article published")) }
                    .onFailure { e -> _uiEvent.send(UiEvent.ShowError("Publish failed: ${e.localizedMessage}")) }
            }
        }
    }

    fun updateArticle(article: Article) {
        requireAdmin {
            viewModelScope.launch {
                runCatching { repository.updateArticle(article) }
                    .onSuccess { _uiEvent.send(UiEvent.ShowMessage("Article updated")) }
                    .onFailure { e -> _uiEvent.send(UiEvent.ShowError("Update failed: ${e.localizedMessage}")) }
            }
        }
    }

    fun deleteArticle(articleId: String) {
        requireAdmin {
            viewModelScope.launch {
                runCatching { repository.deleteArticle(articleId) }
                    .onSuccess { _uiEvent.send(UiEvent.ShowMessage("Article deleted")) }
                    .onFailure { e -> _uiEvent.send(UiEvent.ShowError("Delete failed: ${e.localizedMessage}")) }
            }
        }
    }

    // ─── Helpers ────────────────────────────────────────────────
    private fun emitError(source: String, e: Throwable) {
        viewModelScope.launch {
            _uiEvent.send(UiEvent.ShowError("Failed to load $source: ${e.localizedMessage}"))
        }
    }

    private inline fun requireAdmin(block: () -> Unit) {
        if (isAdmin.value) {
            block()
        } else {
            viewModelScope.launch {
                _uiEvent.send(UiEvent.ShowError("Admin access required"))
            }
        }
    }
}