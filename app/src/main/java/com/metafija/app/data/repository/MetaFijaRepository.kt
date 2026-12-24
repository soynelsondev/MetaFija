package com.metafija.app.data.repository

import com.metafija.app.data.local.dao.GoalDao
import com.metafija.app.data.local.dao.SettingsDao
import com.metafija.app.data.local.entity.AppSettingsEntity
import com.metafija.app.data.local.entity.GoalEntity
import com.metafija.app.data.local.entity.SubGoalEntity
import com.metafija.app.data.local.model.CurrencyType
import com.metafija.app.data.local.model.GoalCategory
import com.metafija.app.data.local.model.GoalPriority
import com.metafija.app.data.local.model.GoalWithSubGoals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

data class SubGoalDraft(
    val name: String,
    val targetAmount: Double,
    val initialSaved: Double = 0.0
)

class MetaFijaRepository(
    private val goalDao: GoalDao,
    private val settingsDao: SettingsDao
) {
    val goalsFlow: Flow<List<GoalWithSubGoals>> = goalDao.observeAllGoalsWithSubGoals()

    val bcvRateFlow: Flow<Double> = settingsDao.observeSettings().map { it?.bcvRate ?: DEFAULT_BCV_RATE }

    suspend fun saveBcvRate(rate: Double) {
        if (rate <= 0.0) return
        settingsDao.upsertSettings(
            AppSettingsEntity(
                id = 1,
                bcvRate = rate,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createGoal(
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
        subGoals: List<SubGoalDraft>
    ): Long {
        val validSubs = if (isComposite) {
            subGoals.filter { it.name.isNotBlank() && it.targetAmount > 0.0 }
        } else {
            emptyList()
        }
        val safeTarget = if (isComposite) {
            validSubs.sumOf { it.targetAmount }
        } else {
            targetAmount.coerceAtLeast(0.0)
        }
        val safeInitialSaved = if (isComposite) {
            0.0
        } else {
            initialSaved.coerceIn(0.0, safeTarget)
        }

        val entity = GoalEntity(
            name = name.trim(),
            category = category.label,
            currency = currency.code,
            priority = priority.label,
            deadlineEpochDay = deadlineEpochDay,
            targetAmount = safeTarget,
            currentAmount = safeInitialSaved,
            iconKey = iconKey,
            imageUri = imageUri,
            isComposite = isComposite && validSubs.isNotEmpty()
        )
        val subEntities = validSubs.map { sub ->
            val subSaved = sub.initialSaved.coerceIn(0.0, sub.targetAmount)
            SubGoalEntity(
                goalId = 0,
                name = sub.name.trim(),
                targetAmount = sub.targetAmount,
                currentAmount = subSaved,
                isCompleted = subSaved >= sub.targetAmount
            )
        }
        return goalDao.insertGoalWithSubGoals(entity, subEntities)
    }

    suspend fun addContribution(
        goalId: Long,
        subGoalId: Long?,
        amount: Double,
        currency: CurrencyType,
        note: String = ""
    ): Boolean {
        if (amount <= 0.0) return false
        return goalDao.recordContributionSafely(
            goalId = goalId,
            subGoalId = subGoalId,
            amount = amount,
            currency = currency.code,
            note = note
        )
    }

    suspend fun deleteGoal(goalId: Long) {
        goalDao.deleteGoalById(goalId)
    }

    suspend fun seedSampleGoals() {
        val today = LocalDate.now()
        createGoal(
            name = "Laptop de trabajo",
            category = GoalCategory.INFORMATICA,
            currency = CurrencyType.USD,
            priority = GoalPriority.ALTA,
            deadlineEpochDay = today.plusDays(45).toEpochDay(),
            targetAmount = 1000.0,
            initialSaved = 650.0,
            iconKey = "laptop",
            imageUri = null,
            isComposite = false,
            subGoals = emptyList()
        )
        createGoal(
            name = "Mi Setup",
            category = GoalCategory.ELECTRONICA,
            currency = CurrencyType.USDT,
            priority = GoalPriority.MEDIA,
            deadlineEpochDay = null,
            targetAmount = 1000.0,
            initialSaved = 0.0,
            iconKey = "monitor",
            imageUri = null,
            isComposite = true,
            subGoals = listOf(
                SubGoalDraft("Monitor 27\"", 400.0, 320.0),
                SubGoalDraft("Teclado mecánico", 200.0, 100.0),
                SubGoalDraft("Silla ergonómica", 400.0, 160.0)
            )
        )
    }

    companion object {
        const val DEFAULT_BCV_RATE = 52.40
    }
}
