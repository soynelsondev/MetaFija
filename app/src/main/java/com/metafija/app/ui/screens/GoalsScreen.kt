package com.metafija.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metafija.app.data.local.entity.SubGoalEntity
import com.metafija.app.data.local.model.CurrencyType
import com.metafija.app.data.local.model.GoalCategory
import com.metafija.app.data.local.model.GoalPriority
import com.metafija.app.data.local.model.GoalWithSubGoals
import com.metafija.app.ui.theme.AccentEmerald
import com.metafija.app.ui.theme.AccentEmeraldDarkText
import com.metafija.app.ui.theme.AccentSky
import com.metafija.app.ui.theme.BackgroundDark
import com.metafija.app.ui.theme.BorderDark
import com.metafija.app.ui.theme.PriorityHigh
import com.metafija.app.ui.theme.PriorityLow
import com.metafija.app.ui.theme.PriorityMedium
import com.metafija.app.ui.theme.SurfaceDark
import com.metafija.app.ui.theme.SurfaceInnerDark
import com.metafija.app.ui.theme.TextPrimaryDark
import com.metafija.app.ui.theme.TextSecondaryDark
import com.metafija.app.ui.theme.TrackDark
import com.metafija.app.ui.util.Formatters
import com.metafija.app.ui.viewmodel.GoalsUiState
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private data class AbonoTarget(
    val goalWithSubGoals: GoalWithSubGoals,
    val initialSubGoalId: Long?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    uiState: GoalsUiState,
    onSelectCategory: (GoalCategory?) -> Unit,
    onSelectPriority: (GoalPriority?) -> Unit,
    onUpdateBcvRate: (Double) -> Unit,
    onAddContribution: (Long, Long?, Double, CurrencyType, String) -> Unit,
    onDeleteGoal: (Long) -> Unit,
    onSeedSampleGoals: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var expandedGoalIds by remember { mutableStateOf(setOf<Long>()) }
    var showBcvDialog by remember { mutableStateOf(false) }
    var abonoTarget by remember { mutableStateOf<AbonoTarget?>(null) }
    var goalToDelete by remember { mutableStateOf<GoalWithSubGoals?>(null) }

    Scaffold(
        containerColor = BackgroundDark,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToRegister,
                containerColor = AccentEmerald,
                contentColor = AccentEmeraldDarkText,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Registrar nueva meta")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header + BCV Badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Mis Metas",
                            color = TextPrimaryDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "¿Cuánto te falta para lograrlo?",
                            color = TextSecondaryDark,
                            fontSize = 13.sp
                        )
                    }
                    Surface(
                        onClick = { showBcvDialog = true },
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, BorderDark)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "BCV",
                                color = AccentEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Bs. ${Formatters.formatNumber(uiState.bcvRate)}",
                                color = TextPrimaryDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editar tasa BCV",
                                tint = TextSecondaryDark,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Summary Card
            item {
                SummaryCard(uiState = uiState)
            }

            // Category Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "Todas",
                            selected = uiState.selectedCategory == null,
                            accentColor = AccentEmerald,
                            onClick = { onSelectCategory(null) }
                        )
                        GoalCategory.entries.forEach { category ->
                            FilterPill(
                                label = category.label,
                                selected = uiState.selectedCategory == category,
                                accentColor = AccentEmerald,
                                onClick = { onSelectCategory(category) }
                            )
                        }
                    }

                    // Priority Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Prioridad:",
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        FilterPill(
                            label = "Todas",
                            selected = uiState.selectedPriority == null,
                            accentColor = AccentEmerald,
                            onClick = { onSelectPriority(null) }
                        )
                        GoalPriority.entries.forEach { priority ->
                            FilterPill(
                                label = priority.label,
                                selected = uiState.selectedPriority == priority,
                                accentColor = priorityColor(priority),
                                onClick = { onSelectPriority(priority) }
                            )
                        }
                    }
                }
            }

            // Empty state or Goals list
            if (uiState.filteredGoals.isEmpty()) {
                item {
                    EmptyGoalsCard(
                        hasAnyGoals = uiState.allGoals.isNotEmpty(),
                        onCreateClick = onNavigateToRegister,
                        onSeedSamples = onSeedSampleGoals
                    )
                }
            } else {
                items(
                    items = uiState.filteredGoals,
                    key = { it.goal.id }
                ) { item ->
                    val isExpanded = expandedGoalIds.contains(item.goal.id)
                    GoalCard(
                        item = item,
                        bcvRate = uiState.bcvRate,
                        isExpanded = isExpanded,
                        onToggleExpand = {
                            expandedGoalIds = if (isExpanded) {
                                expandedGoalIds - item.goal.id
                            } else {
                                expandedGoalIds + item.goal.id
                            }
                        },
                        onAbonarGoal = {
                            abonoTarget = AbonoTarget(
                                goalWithSubGoals = item,
                                initialSubGoalId = null
                            )
                        },
                        onAbonarSubGoal = { sub ->
                            abonoTarget = AbonoTarget(
                                goalWithSubGoals = item,
                                initialSubGoalId = sub.id
                            )
                        },
                        onDeleteClick = { goalToDelete = item }
                    )
                }
            }
        }
    }

    // Edit BCV Rate Dialog
    if (showBcvDialog) {
        EditBcvRateDialog(
            currentRate = uiState.bcvRate,
            onDismiss = { showBcvDialog = false },
            onSave = { newRate ->
                onUpdateBcvRate(newRate)
                showBcvDialog = false
            }
        )
    }

    // Quick Abono Bottom Sheet
    abonoTarget?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { abonoTarget = null },
            containerColor = SurfaceDark,
            contentColor = TextPrimaryDark
        ) {
            AbonoBottomSheetContent(
                target = target,
                bcvRate = uiState.bcvRate,
                onConfirm = { chosenSubGoalId, amount, note ->
                    onAddContribution(
                        target.goalWithSubGoals.goal.id,
                        chosenSubGoalId,
                        amount,
                        target.goalWithSubGoals.currencyType,
                        note
                    )
                    abonoTarget = null
                },
                onCancel = { abonoTarget = null }
            )
        }
    }

    // Confirm Delete Dialog
    goalToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { goalToDelete = null },
            containerColor = SurfaceDark,
            titleContentColor = TextPrimaryDark,
            textContentColor = TextSecondaryDark,
            title = { Text("Eliminar meta") },
            text = { Text("¿Seguro que deseas eliminar \"${item.goal.name}\" y sus sub-metas?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteGoal(item.goal.id)
                        goalToDelete = null
                    }
                ) {
                    Text("Eliminar", color = PriorityHigh, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { goalToDelete = null }) {
                    Text("Cancelar", color = TextSecondaryDark)
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(uiState: GoalsUiState) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Total faltante (eq. USD)",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$${Formatters.formatNumber(uiState.totalRemainingUsd)}",
                        color = TextPrimaryDark,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Ahorrado",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$${Formatters.formatNumber(uiState.totalSavedUsd)}",
                        color = AccentEmerald,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            MinimalProgressBar(
                progress = uiState.globalProgressFraction,
                barColor = AccentEmerald,
                height = 8.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${uiState.globalProgressPercent}% completado",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
                Text(
                    text = "≈ Bs. ${Formatters.formatNumber(uiState.totalRemainingUsd * uiState.bcvRate)}",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun GoalCard(
    item: GoalWithSubGoals,
    bcvRate: Double,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onAbonarGoal: () -> Unit,
    onAbonarSubGoal: (SubGoalEntity) -> Unit,
    onDeleteClick: () -> Unit
) {
    val deadline = Formatters.deadlineStatus(item.goal.deadlineEpochDay)
    val prioColor = priorityColor(item.priorityEnum)

    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.hasSubGoals) { onToggleExpand() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Minimalist Photo or Vector Icon
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceInnerDark)
                        .border(1.dp, BorderDark, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!item.goal.imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = item.goal.imageUri,
                            contentDescription = item.goal.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Formatters.iconForKey(item.goal.iconKey),
                            contentDescription = item.goal.category,
                            tint = AccentEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.goal.name,
                                color = TextPrimaryDark,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = prioColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, prioColor.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = item.priorityEnum.label,
                                    color = prioColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.progressPercent}%",
                            color = AccentEmerald,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.goal.category,
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                        Text("•", color = TextSecondaryDark, fontSize = 12.sp)
                        Text(
                            text = item.currencyType.code,
                            color = AccentEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text("•", color = TextSecondaryDark, fontSize = 12.sp)
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (deadline.isUrgent) PriorityMedium else TextSecondaryDark,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = deadline.label,
                            color = if (deadline.isUrgent) PriorityMedium else TextSecondaryDark,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            MinimalProgressBar(
                progress = item.progressFraction,
                barColor = AccentEmerald,
                height = 8.dp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${Formatters.formatMoney(item.effectiveSaved, item.currencyType)} / ${Formatters.formatMoney(item.effectiveTarget, item.currencyType)}",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
                Text(
                    text = if (item.isCompleted) {
                        "¡Meta lograda!"
                    } else {
                        "Te faltan ${Formatters.formatMoney(item.remainingAmount, item.currencyType)}"
                    },
                    color = if (item.isCompleted) AccentEmerald else TextPrimaryDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.hasSubGoals) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleExpand() }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = TextSecondaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isExpanded) "Ocultar sub-metas" else "Ver ${item.subGoals.size} sub-metas",
                            color = TextSecondaryDark,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    val bcvEq = Formatters.toBcvEquivalent(item.remainingAmount, item.currencyType, bcvRate)
                    val usdEq = Formatters.toUsdEquivalent(item.remainingAmount, item.currencyType, bcvRate)
                    val secondaryText = if (item.currencyType == CurrencyType.BCV) {
                        "≈ $${Formatters.formatNumber(usdEq)} USD"
                    } else {
                        "≈ Bs. ${Formatters.formatNumber(bcvEq)}"
                    }
                    Text(
                        text = secondaryText,
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar meta",
                            tint = TextSecondaryDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!item.isCompleted) {
                        Surface(
                            onClick = onAbonarGoal,
                            color = AccentEmerald.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "+ Abonar",
                                color = AccentEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "✓ Completada",
                            color = AccentEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Expandable sub-goals section
            AnimatedVisibility(visible = item.hasSubGoals && isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = BorderDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    item.subGoals.forEach { sub ->
                        SubGoalRow(
                            subGoal = sub,
                            currency = item.currencyType,
                            onAbonar = { onAbonarSubGoal(sub) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubGoalRow(
    subGoal: SubGoalEntity,
    currency: CurrencyType,
    onAbonar: () -> Unit
) {
    val remaining = max(0.0, subGoal.targetAmount - subGoal.currentAmount)
    val fraction = if (subGoal.targetAmount > 0.0) {
        min(1f, (subGoal.currentAmount / subGoal.targetAmount).toFloat()).coerceAtLeast(0f)
    } else {
        0f
    }
    val pct = (fraction * 100f).roundToInt()

    Surface(
        color = SurfaceInnerDark,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subGoal.name,
                    color = TextPrimaryDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (remaining > 0.0001) {
                    Text(
                        text = "+ Abonar",
                        color = AccentEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onAbonar() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                } else {
                    Text(
                        text = "✓ Lista",
                        color = AccentEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            MinimalProgressBar(
                progress = fraction,
                barColor = if (pct >= 100) AccentEmerald else AccentSky,
                height = 6.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${Formatters.formatMoney(subGoal.currentAmount, currency)} / ${Formatters.formatMoney(subGoal.targetAmount, currency)} ($pct%)",
                    color = TextSecondaryDark,
                    fontSize = 11.sp
                )
                Text(
                    text = if (remaining <= 0.0001) "¡Lista!" else "Falta ${Formatters.formatMoney(remaining, currency)}",
                    color = if (remaining <= 0.0001) AccentEmerald else TextPrimaryDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun EmptyGoalsCard(
    hasAnyGoals: Boolean,
    onCreateClick: () -> Unit,
    onSeedSamples: () -> Unit
) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (hasAnyGoals) "Sin metas en este filtro" else "Aún no tienes metas registradas",
                color = TextPrimaryDark,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = if (hasAnyGoals) {
                    "Prueba cambiando la categoría o prioridad seleccionada."
                } else {
                    "Crea tu primera meta individual o compuesta con sub-metas."
                },
                color = TextSecondaryDark,
                fontSize = 13.sp
            )
            if (!hasAnyGoals) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onCreateClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentEmerald,
                            contentColor = AccentEmeraldDarkText
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Crear meta", fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = onSeedSamples,
                        border = BorderStroke(1.dp, BorderDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cargar ejemplos", color = TextSecondaryDark)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditBcvRateDialog(
    currentRate: Double,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var rateText by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", currentRate)) }
    val parsed = rateText.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        titleContentColor = TextPrimaryDark,
        textContentColor = TextSecondaryDark,
        title = { Text("Editar Tasa BCV") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Se guarda localmente en Room sin depender de internet.",
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it },
                    label = { Text("1 USD / USDT en Bolívares (Bs.)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentEmerald,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextPrimaryDark,
                        unfocusedTextColor = TextPrimaryDark
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null && parsed > 0.0) onSave(parsed) },
                enabled = parsed != null && parsed > 0.0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentEmerald,
                    contentColor = AccentEmeraldDarkText
                )
            ) {
                Text("Guardar", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondaryDark)
            }
        }
    )
}

@Composable
private fun AbonoBottomSheetContent(
    target: AbonoTarget,
    bcvRate: Double,
    onConfirm: (Long?, Double, String) -> Unit,
    onCancel: () -> Unit
) {
    val goalItem = target.goalWithSubGoals
    val currency = goalItem.currencyType
    val pendingSubGoals = remember(goalItem) {
        goalItem.subGoals.filter { (it.targetAmount - it.currentAmount) > 0.0001 }
    }

    var selectedSubGoalId by remember(target) { mutableStateOf(target.initialSubGoalId) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    val activeSub = pendingSubGoals.firstOrNull { it.id == selectedSubGoalId }
    val maxAllowed = if (activeSub != null) {
        max(0.0, activeSub.targetAmount - activeSub.currentAmount)
    } else {
        goalItem.remainingAmount
    }

    val parsedAmount = amountText.replace(',', '.').toDoubleOrNull()
    val exceedsRemaining = parsedAmount != null && parsedAmount > maxAllowed + 0.0001
    val isNonPositive = parsedAmount != null && parsedAmount <= 0.0
    val isValidAmount = parsedAmount != null && parsedAmount > 0.0 && !exceedsRemaining && maxAllowed > 0.0001

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Registrar abono",
            color = TextPrimaryDark,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = if (activeSub != null) {
                "${goalItem.goal.name} · ${activeSub.name} (${currency.code})"
            } else {
                "${goalItem.goal.name} (${currency.code})"
            },
            color = TextSecondaryDark,
            fontSize = 13.sp
        )

        // If composite goal, allow choosing between whole goal or a specific pending sub-goal
        if (goalItem.hasSubGoals && pendingSubGoals.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Aplicar abono a:",
                    color = TextSecondaryDark,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterPill(
                        label = "Toda la meta",
                        selected = selectedSubGoalId == null,
                        accentColor = AccentEmerald,
                        onClick = { selectedSubGoalId = null }
                    )
                    pendingSubGoals.forEach { sub ->
                        FilterPill(
                            label = sub.name,
                            selected = selectedSubGoalId == sub.id,
                            accentColor = AccentSky,
                            onClick = { selectedSubGoalId = sub.id }
                        )
                    }
                }
                if (selectedSubGoalId == null) {
                    Text(
                        text = "Se distribuirá automáticamente en las sub-metas pendientes.",
                        color = TextSecondaryDark,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Remaining info + one-tap fill exact remaining
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Máximo faltante: ${Formatters.formatMoney(maxAllowed, currency)}",
                color = TextSecondaryDark,
                fontSize = 12.sp
            )
            if (maxAllowed > 0.0001) {
                Surface(
                    onClick = {
                        amountText = String.format(java.util.Locale.US, "%.2f", maxAllowed)
                    },
                    color = AccentEmerald.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Completar todo",
                        color = AccentEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Monto (${currency.code})") },
            singleLine = true,
            isError = exceedsRemaining || isNonPositive,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentEmerald,
                unfocusedBorderColor = BorderDark,
                errorBorderColor = PriorityHigh,
                focusedTextColor = TextPrimaryDark,
                unfocusedTextColor = TextPrimaryDark
            )
        )

        if (exceedsRemaining) {
            Text(
                text = "No puedes colocar más de lo que falta (${Formatters.formatMoney(maxAllowed, currency)}).",
                color = PriorityHigh,
                fontSize = 12.sp
            )
        } else if (isNonPositive) {
            Text(
                text = "Ingresa un monto mayor a 0.",
                color = PriorityHigh,
                fontSize = 12.sp
            )
        } else if (parsedAmount != null && parsedAmount > 0.0) {
            val eqLabel = if (currency == CurrencyType.BCV) {
                "≈ $${Formatters.formatNumber(parsedAmount / bcvRate)} USD"
            } else {
                "≈ Bs. ${Formatters.formatNumber(parsedAmount * bcvRate)}"
            }
            Text(
                text = "Equivalente a tasa BCV: $eqLabel",
                color = AccentEmerald,
                fontSize = 12.sp
            )
        }

        OutlinedTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = { Text("Nota (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentEmerald,
                unfocusedBorderColor = BorderDark,
                focusedTextColor = TextPrimaryDark,
                unfocusedTextColor = TextPrimaryDark
            )
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                border = BorderStroke(1.dp, BorderDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancelar", color = TextSecondaryDark)
            }
            Button(
                onClick = {
                    if (isValidAmount && parsedAmount != null) {
                        onConfirm(selectedSubGoalId, parsedAmount, noteText)
                    }
                },
                enabled = isValidAmount,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentEmerald,
                    contentColor = AccentEmeraldDarkText,
                    disabledContainerColor = TrackDark,
                    disabledContentColor = TextSecondaryDark
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Sumar abono", fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (selected) accentColor.copy(alpha = 0.14f) else SurfaceDark,
        shape = CircleShape,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor.copy(alpha = 0.4f) else BorderDark
        )
    ) {
        Text(
            text = label,
            color = if (selected) accentColor else TextSecondaryDark,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun MinimalProgressBar(
    progress: Float,
    barColor: Color,
    height: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(TrackDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(height)
                .clip(CircleShape)
                .background(barColor)
        )
    }
}

fun priorityColor(priority: GoalPriority): Color = when (priority) {
    GoalPriority.ALTA -> PriorityHigh
    GoalPriority.MEDIA -> PriorityMedium
    GoalPriority.BAJA -> PriorityLow
}
