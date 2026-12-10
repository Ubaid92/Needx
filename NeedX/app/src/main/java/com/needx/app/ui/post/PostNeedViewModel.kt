package com.needx.app.ui.post

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.needx.app.NeedXApplication
import com.needx.app.data.NeedCategory
import com.needx.app.data.NeedDraft
import com.needx.app.data.NeedRepository
import com.needx.app.data.Pricing
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostNeedUiState(
    val title: String = "",
    val description: String = "",
    val category: NeedCategory? = null,
    val area: String? = null,
    val budget: String = "",
    val reward: String = "",
    val showErrors: Boolean = false,
    val submitting: Boolean = false,
    val posted: Boolean = false,
    val errorMessage: String? = null
) {
    val titleError get() = if (title.trim().length < 5) "At least 5 characters" else null
    val descriptionError get() = if (description.trim().length < 10) "At least 10 characters" else null
    val categoryError get() = if (category == null) "Choose a category" else null
    val areaError get() = if (area == null) "Choose an area" else null
    val budgetError get() = if ((budget.toIntOrNull() ?: 0) <= 0) "Enter your maximum budget" else null
    val rewardError
        get() = if ((reward.toIntOrNull() ?: 0) < Pricing.MIN_REWARD)
            "Minimum reward is Rs. ${Pricing.MIN_REWARD}" else null

    val isValid
        get() = titleError == null && descriptionError == null && categoryError == null &&
            areaError == null && budgetError == null && rewardError == null
}

class PostNeedViewModel(private val repository: NeedRepository) : ViewModel() {

    private val _state = MutableStateFlow(PostNeedUiState())
    val state: StateFlow<PostNeedUiState> = _state.asStateFlow()

    fun onTitle(v: String) = _state.update { it.copy(title = v.take(80)) }
    fun onDescription(v: String) = _state.update { it.copy(description = v.take(500)) }
    fun onCategory(v: NeedCategory) = _state.update { it.copy(category = v) }
    fun onArea(v: String) = _state.update { it.copy(area = v) }
    fun onBudget(v: String) = _state.update { it.copy(budget = v.filter(Char::isDigit).take(8)) }
    fun onReward(v: String) = _state.update { it.copy(reward = v.filter(Char::isDigit).take(7)) }

    fun submit() {
        val s = _state.value
        if (s.submitting) return
        if (!s.isValid) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        _state.update { it.copy(submitting = true, errorMessage = null) }
        viewModelScope.launch {
            val draft = NeedDraft(
                title = s.title,
                description = s.description,
                category = s.category!!,
                area = s.area!!,
                budget = s.budget.toInt(),
                reward = s.reward.toInt()
            )
            repository.postNeed(draft)
                .onSuccess { _state.update { it.copy(submitting = false, posted = true) } }
                .onFailure { e ->
                    _state.update {
                        it.copy(submitting = false, errorMessage = e.message ?: "Could not post. Try again.")
                    }
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as NeedXApplication
                PostNeedViewModel(app.container.needRepository)
            }
        }
    }
}
