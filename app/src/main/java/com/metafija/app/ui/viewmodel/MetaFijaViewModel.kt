package com.metafija.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.metafija.app.data.local.model.CurrencyType
import com.metafija.app.data.local.model.GoalCategory
import com.metafija.app.data.local.model.GoalPriority
import com.metafija.app.data.local.model.GoalWithSubGoals
import com.metafija.app.data.repository.MetaFijaRepository
import com.metafija.app.data.repository.SubGoalDraft
import com.metafija.app.ui.util.Formatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class GoalsUiState(
    val allGoals: List<GoalWithSubGoals> = emptyList(),
    val filteredGoals: List<GoalWithSubGoals> = emptyList(),
    val selectedCategory: GoalCategory? = null, // null = Todas
    val selectedPriority: GoalPriority? = null, // null = Todas
    val bcvRate: Double = MetaFijaRepository.DEFAULT_BCV_RATE,
    val totalSavedUsd: Double = 0.0,
    val totalRemainingUsd: Double = 0.0,
    val globalProgressFraction: Float = 0f,
    val globalProgressPercent: Int = 0
)

class MetaFijaViewModel(
    private val repository: MetaFijaRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<GoalCategory?>(null)
    private val selectedPriority = MutableStateFlow<GoalPriority?>(null)

    val uiState: StateFlow<GoalsUiState> = combine(
        repository.goalsFlow,
        repository.bcvRateFlow,
        selectedCategory,
        selectedPriority
    ) { goals, bcvRate, catFilter, prioFilter ->
        val filtered = goals
            .filter { item ->
                val matchCat = catFilter == null || item.categoryEnum == catFilter
                val matchPrio = prioFilter == null || item.priorityEnum == prioFilter
                matchCat && matchPrio
            }
            .sortedWith(
                compareBy<GoalWithSubGoals> { it.isCompleted }
                    .thenBy { it.priorityEnum.sortOrder }
                    .thenBy { it.goal.deadlineEpochDay ?: Long.MAX_VALUE }
            )

        val totalTargetUsd = goals.sumOf {
            Formatters.toUsdEquivalent(it.effectiveTarget, it.currencyType, bcvRate)
        }
        val totalSavedUsd = goals.sumOf {
            Formatters.toUsdEquivalent(it.effectiveSaved, it.currencyType, bcvRate)
        }
        val totalRemainingUsd = max(0.0, totalTargetUsd - totalSavedUsd)
        val fraction = if (totalTargetUsd > 0.0) {
            min(1f, (totalSavedUsd / totalTargetUsd).toFloat()).coerceAtLeast(0f)
        } else {
            0f
        }

        GoalsUiState(
            allGoals = goals,
            filteredGoals = filtered,
            selectedCategory = catFilter,
            selectedPriority = prioFilter,
            bcvRate = bcvRate,
            totalSavedUsd = totalSavedUsd,
            totalRemainingUsd = totalRemainingUsd,
            globalProgressFraction = fraction,
            globalProgressPercent = (fraction * 100f).roundToInt()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GoalsUiState()
    )

    fun selectCategory(category: GoalCategory?) {
        selectedCategory.update { category }
    }

    fun selectPriority(priority: GoalPriority?) {
        selectedPriority.update { priority }
    }

    fun updateBcvRate(rate: Double) {
        if (rate <= 0.0) return
        viewModelScope.launch {
            repository.saveBcvRate(rate)
        }
    }

    fun createGoal(
        name: String,
        category: GoalCategory,
        currency: CurrencyType,
        priority: GoalPriority,
        deadlineEpochDay: Long?,
        targetAmount: Double,
        initialSaved: Double,
        iconKey: String,
        imageUri: String?,
        isComposite: Boolean,
        subGoals: List<SubGoalDraft>,
        onSaved: () -> Unit = {}
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createGoal(
                name = name,
                category = category,
                currency = currency,
                priority = priority,
                deadlineEpochDay = deadlineEpochDay,
                targetAmount = targetAmount,
                initialSaved = initialSaved,
                iconKey = iconKey,
                imageUri = imageUri,
                isComposite = isComposite,
                subGoals = subGoals
            )
            onSaved()
        }
    }

    fun addContribution(
        goalId: Long,
        subGoalId: Long?,
        amount: Double,
        currency: CurrencyType,
        note: String = ""
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            repository.addContribution(goalId, subGoalId, amount, currency, note)
        }
    }

    fun deleteGoal(goalId: Long) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    fun seedSampleGoals() {
        viewModelScope.launch {
            repository.seedSampleGoals()
        }
    }

    class Factory(private val repository: MetaFijaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MetaFijaViewModel(repository) as T
        }
    }
}
