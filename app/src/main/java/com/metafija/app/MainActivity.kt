package com.metafija.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.metafija.app.ui.screens.GoalsScreen
import com.metafija.app.ui.screens.RegisterGoalScreen
import com.metafija.app.ui.theme.MetaFijaTheme
import com.metafija.app.ui.viewmodel.MetaFijaViewModel

private object Routes {
    const val GOALS = "goals"
    const val REGISTER = "register"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MetaFijaApplication

        setContent {
            MetaFijaTheme {
                val navController = rememberNavController()
                val viewModel: MetaFijaViewModel = viewModel(
                    factory = MetaFijaViewModel.Factory(app.repository)
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                NavHost(
                    navController = navController,
                    startDestination = Routes.GOALS
                ) {
                    composable(Routes.GOALS) {
                        GoalsScreen(
                            uiState = uiState,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectPriority = viewModel::selectPriority,
                            onUpdateBcvRate = viewModel::updateBcvRate,
                            onAddContribution = viewModel::addContribution,
                            onDeleteGoal = viewModel::deleteGoal,
                            onSeedSampleGoals = viewModel::seedSampleGoals,
                            onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
                        )
                    }
                    composable(Routes.REGISTER) {
                        RegisterGoalScreen(
                            bcvRate = uiState.bcvRate,
                            onBack = { navController.popBackStack() },
                            onSaveGoal = { name, category, currency, priority, deadlineEpochDay,
                                targetAmount, initialSaved, iconKey, imageUri, isComposite, subGoals ->
                                viewModel.createGoal(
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
                                    subGoals = subGoals,
                                    onSaved = { navController.popBackStack() }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
