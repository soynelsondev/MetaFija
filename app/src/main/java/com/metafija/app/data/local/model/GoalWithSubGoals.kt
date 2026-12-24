package com.metafija.app.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.metafija.app.data.local.entity.GoalEntity
import com.metafija.app.data.local.entity.SubGoalEntity
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class GoalWithSubGoals(
    @Embedded val goal: GoalEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "goal_id"
    )
    val subGoals: List<SubGoalEntity>
) {
    val currencyType: CurrencyType
        get() = CurrencyType.fromCode(goal.currency)

    val categoryEnum: GoalCategory
        get() = GoalCategory.fromLabel(goal.category)

    val priorityEnum: GoalPriority
        get() = GoalPriority.fromLabel(goal.priority)

    val hasSubGoals: Boolean
        get() = goal.isComposite && subGoals.isNotEmpty()

    val effectiveTarget: Double
        get() = if (hasSubGoals) subGoals.sumOf { it.targetAmount } else goal.targetAmount

    val effectiveSaved: Double
        get() = if (hasSubGoals) subGoals.sumOf { it.currentAmount } else goal.currentAmount

    val remainingAmount: Double
        get() = max(0.0, effectiveTarget - effectiveSaved)

    val progressFraction: Float
        get() = if (effectiveTarget > 0.0) {
            min(1f, (effectiveSaved / effectiveTarget).toFloat()).coerceAtLeast(0f)
        } else {
            0f
        }

    val progressPercent: Int
        get() = (progressFraction * 100f).roundToInt()

    val isCompleted: Boolean
        get() = effectiveTarget > 0.0 && remainingAmount <= 0.0001
}
