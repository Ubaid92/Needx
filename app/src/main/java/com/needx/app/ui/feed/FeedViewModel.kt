package com.needx.app.ui.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.needx.app.NeedXApplication
import com.needx.app.data.Need
import com.needx.app.data.NeedCategory
import com.needx.app.data.NeedRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class FeedUiState(
    val needs: List<Need> = emptyList(),
    val query: String = "",
    val category: NeedCategory? = null,
    val area: String? = null
)

class FeedViewModel(repository: NeedRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<NeedCategory?>(null)
    private val area = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FeedUiState> = combine(
        repository.needs, query, category, area
    ) { needs, q, c, a ->
        val filtered = needs
            .filter { c == null || it.category == c }
            .filter { a == null || it.area == a }
            .filter {
                q.isBlank() ||
                    it.title.contains(q, ignoreCase = true) ||
                    it.description.contains(q, ignoreCase = true)
            }
            .sortedByDescending { it.createdAt }
        FeedUiState(filtered, q, c, a)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeedUiState())

    fun onQueryChange(value: String) { query.value = value }
    fun onCategorySelected(value: NeedCategory?) { category.value = value }
    fun onAreaSelected(value: String?) { area.value = value }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NeedXApplication
                FeedViewModel(app.container.needRepository)
            }
        }
    }
}
