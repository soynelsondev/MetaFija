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

@Dao
interface GoalDao {
    @Transaction
    @Query("SELECT * FROM goals ORDER BY created_at DESC")
    fun observeAllGoalsWithSubGoals(): Flow<List<GoalWithSubGoals>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubGoals(subGoals: List<SubGoalEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContribution(contribution: ContributionEntity)

    @Query("UPDATE goals SET current_amount = current_amount + :delta WHERE id = :goalId")
    suspend fun incrementGoalSaved(goalId: Long, delta: Double)

    @Query(
        """
        UPDATE sub_goals
        SET current_amount = current_amount + :delta,
            is_completed = CASE WHEN (current_amount + :delta) >= target_amount THEN 1 ELSE 0 END
        WHERE id = :subGoalId
        """
    )
    suspend fun incrementSubGoalSaved(subGoalId: Long, delta: Double)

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

    @Transaction
    suspend fun recordContribution(
        goalId: Long,
        subGoalId: Long?,
        amount: Double,
        currency: String,
        note: String = ""
    ) {
        if (subGoalId != null) {
            incrementSubGoalSaved(subGoalId, amount)
        } else {
            incrementGoalSaved(goalId, amount)
        }
        insertContribution(
            ContributionEntity(
                goalId = goalId,
                subGoalId = subGoalId,
                amount = amount,
                currency = currency,
                note = note
            )
        )
    }
}
