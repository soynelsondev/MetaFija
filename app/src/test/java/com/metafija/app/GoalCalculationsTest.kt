package com.metafija.app

import com.metafija.app.data.local.entity.GoalEntity
import com.metafija.app.data.local.entity.SubGoalEntity
import com.metafija.app.data.local.model.CurrencyType
import com.metafija.app.data.local.model.GoalWithSubGoals
import com.metafija.app.ui.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoalCalculationsTest {

    @Test
    fun singleGoalProgressAndRemainingAreAccurate() {
        val goal = GoalWithSubGoals(
            goal = GoalEntity(
                id = 1,
                name = "Laptop",
                category = "Informática",
                currency = "USD",
                priority = "Alta",
                targetAmount = 1000.0,
                currentAmount = 650.0,
                isComposite = false
            ),
            subGoals = emptyList()
        )
        assertEquals(1000.0, goal.effectiveTarget, 0.001)
        assertEquals(650.0, goal.effectiveSaved, 0.001)
        assertEquals(350.0, goal.remainingAmount, 0.001)
        assertEquals(65, goal.progressPercent)
        assertFalse(goal.isCompleted)
    }

    @Test
    fun compositeGoalAggregatesSubGoalsTotals() {
        val goal = GoalWithSubGoals(
            goal = GoalEntity(
                id = 2,
                name = "Mi Setup",
                category = "Electrónica",
                currency = "USDT",
                priority = "Media",
                targetAmount = 0.0,
                currentAmount = 0.0,
                isComposite = true
            ),
            subGoals = listOf(
                SubGoalEntity(1, 2, "Monitor", 400.0, 320.0),
                SubGoalEntity(2, 2, "Teclado", 200.0, 100.0),
                SubGoalEntity(3, 2, "Silla", 400.0, 160.0)
            )
        )
        assertEquals(1000.0, goal.effectiveTarget, 0.001)
        assertEquals(580.0, goal.effectiveSaved, 0.001)
        assertEquals(420.0, goal.remainingAmount, 0.001)
        assertEquals(58, goal.progressPercent)
    }

    @Test
    fun bcvConversionCalculatesUsdAndBsEquivalents() {
        val rate = 50.0
        assertEquals(10.0, Formatters.toUsdEquivalent(500.0, CurrencyType.BCV, rate), 0.001)
        assertEquals(5000.0, Formatters.toBcvEquivalent(100.0, CurrencyType.USD, rate), 0.001)
        assertEquals(5000.0, Formatters.toBcvEquivalent(100.0, CurrencyType.USDT, rate), 0.001)
    }

    @Test
    fun optionalDeadlineFormatsNullAndUrgentStates() {
        val today = LocalDate.of(2026, 12, 24)
        val noLimit = Formatters.deadlineStatus(null, today)
        assertEquals("Sin límite", noLimit.label)
        assertFalse(noLimit.isUrgent)

        val urgent = Formatters.deadlineStatus(today.plusDays(10).toEpochDay(), today)
        assertEquals("Faltan 10d", urgent.label)
        assertTrue(urgent.isUrgent)

        val future = Formatters.deadlineStatus(today.plusDays(45).toEpochDay(), today)
        assertEquals("Faltan 45d", future.label)
        assertFalse(future.isUrgent)
    }

    @Test
    fun completedGoalHasZeroRemainingAndCapsProgressAt100() {
        val goal = GoalWithSubGoals(
            goal = GoalEntity(
                id = 3,
                name = "Audífonos",
                category = "Electrónica",
                currency = "USD",
                priority = "Baja",
                targetAmount = 120.0,
                currentAmount = 120.0,
                isComposite = false
            ),
            subGoals = emptyList()
        )
        assertEquals(0.0, goal.remainingAmount, 0.001)
        assertEquals(100, goal.progressPercent)
        assertTrue(goal.isCompleted)
    }
}
