package com.metafija.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.metafija.app.data.local.entity.ContributionEntity
import com.metafija.app.data.local.entity.GoalEntity
import com.metafija.app.data.local.entity.SubGoalEntity
import com.metafija.app.data.local.model.GoalWithSubGoals
import kotlinx.coroutines.flow.Flow
import kotlin.math.max
import kotlin.math.min

@Dao
interface GoalDao {
    @Transaction
    @Query("SELECT * FROM goals ORDER BY created_at DESC")
    fun observeAllGoalsWithSubGoals(): Flow<List<GoalWithSubGoals>>

    @Transaction
    @Query("SELECT * FROM goals WHERE id = :goalId LIMIT 1")
    suspend fun getGoalWithSubGoalsById(goalId: Long): GoalWithSubGoals?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubGoals(subGoals: List<SubGoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: ContributionEntity)

    @Query(
        """
        UPDATE goals
        SET current_amount = MIN(target_amount, current_amount + :delta)
        WHERE id = :goalId
        """
    )
    suspend fun incrementGoalSavedCapped(goalId: Long, delta: Double)

    @Query(
        """
        UPDATE sub_goals
        SET current_amount = MIN(target_amount, current_amount + :delta),
            is_completed = CASE WHEN (current_amount + :delta) >= target_amount THEN 1 ELSE 0 END
        WHERE id = :subGoalId
        """
    )
    suspend fun incrementSubGoalSavedCapped(subGoalId: Long, delta: Double)

    @Query("DELETE FROM goals WHERE id = :goalId")
    suspend fun deleteGoalById(goalId: Long)

    @Transaction
    suspend fun insertGoalWithSubGoals(
        goal: GoalEntity,
        subGoals: List<SubGoalEntity>
    ): Long {
        val goalId = insertGoal(goal)
        if (subGoals.isNotEmpty()) {
            insertSubGoals(subGoals.map { it.copy(goalId = goalId) })
        }
        return goalId
    }

    /**
     * Records a contribution strictly capped by the remaining amount so saved never exceeds target.
     * For composite goals with subGoalId == null, distributes the amount across incomplete sub-goals in order.
     */
    @Transaction
    suspend fun recordContributionSafely(
        goalId: Long,
        subGoalId: Long?,
        amount: Double,
        currency: String,
        note: String = ""
    ): Boolean {
        if (amount <= 0.0) return false
        val goalWithSubs = getGoalWithSubGoalsById(goalId) ?: return false

        if (subGoalId != null) {
            val sub = goalWithSubs.subGoals.firstOrNull { it.id == subGoalId } ?: return false
            val remaining = max(0.0, sub.targetAmount - sub.currentAmount)
            if (remaining <= 0.0001 || amount > remaining + 0.0001) return false

            val applied = min(amount, remaining)
            incrementSubGoalSavedCapped(subGoalId, applied)
            insertContribution(
                ContributionEntity(
                    goalId = goalId,
                    subGoalId = subGoalId,
                    amount = applied,
                    currency = currency,
                    note = note
                )
            )
            return true
        }

        if (goalWithSubs.hasSubGoals) {
            val totalRemaining = goalWithSubs.remainingAmount
            if (totalRemaining <= 0.0001 || amount > totalRemaining + 0.0001) return false

            var leftToDistribute = min(amount, totalRemaining)
            for (sub in goalWithSubs.subGoals) {
                if (leftToDistribute <= 0.0001) break
                val subRemaining = max(0.0, sub.targetAmount - sub.currentAmount)
                if (subRemaining <= 0.0001) continue
                val chunk = min(leftToDistribute, subRemaining)
                incrementSubGoalSavedCapped(sub.id, chunk)
                insertContribution(
                    ContributionEntity(
                        goalId = goalId,
                        subGoalId = sub.id,
                        amount = chunk,
                        currency = currency,
                        note = note
                    )
                )
                leftToDistribute -= chunk
            }
            return true
        }

        val remaining = goalWithSubs.remainingAmount
        if (remaining <= 0.0001 || amount > remaining + 0.0001) return false

        val applied = min(amount, remaining)
        incrementGoalSavedCapped(goalId, applied)
        insertContribution(
            ContributionEntity(
                goalId = goalId,
                subGoalId = null,
                amount = applied,
                currency = currency,
                note = note
            )
        )
        return true
    }
}
