package com.metafija.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.metafija.app.data.local.model.CurrencyType
import com.metafija.app.data.local.model.GoalCategory
import com.metafija.app.data.local.model.GoalPriority
import com.metafija.app.data.repository.SubGoalDraft
import com.metafija.app.ui.theme.AccentEmerald
import com.metafija.app.ui.theme.AccentEmeraldDarkText
import com.metafija.app.ui.theme.BackgroundDark
import com.metafija.app.ui.theme.BorderDark
import com.metafija.app.ui.theme.PriorityHigh
import com.metafija.app.ui.theme.SurfaceDark
import com.metafija.app.ui.theme.SurfaceInnerDark
import com.metafija.app.ui.theme.TextPrimaryDark
import com.metafija.app.ui.theme.TextSecondaryDark
import com.metafija.app.ui.theme.TrackDark
import com.metafija.app.ui.util.Formatters
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private data class EditableSubGoalRow(
    val id: Long,
    val name: String,
    val targetText: String,
    val savedText: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterGoalScreen(
    bcvRate: Double,
    onBack: () -> Unit,
    onSaveGoal: (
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
    ) -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(GoalCategory.INFORMATICA) }
    var selectedCurrency by remember { mutableStateOf(CurrencyType.USD) }
    var selectedPriority by remember { mutableStateOf(GoalPriority.ALTA) }
    var selectedIconKey by remember { mutableStateOf("laptop") }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }

    var hasDeadline by remember { mutableStateOf(false) }
    var deadlineDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }
    var showDatePicker by remember { mutableStateOf(false) }

    var isComposite by remember { mutableStateOf(false) }
    var targetAmountText by remember { mutableStateOf("") }
    var initialSavedText by remember { mutableStateOf("") }

    var nextRowId by remember { mutableStateOf(3L) }
    val subGoalRows = remember {
        mutableStateListOf(
            EditableSubGoalRow(1L, "", "", ""),
            EditableSubGoalRow(2L, "", "", "")
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Best-effort persistable read permission for local gallery image
            }
            selectedImageUri = uri.toString()
        }
    }

    val parsedSingleTarget = targetAmountText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val parsedInitialSaved = initialSavedText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val singleSavedExceedsTarget = !isComposite && parsedSingleTarget > 0.0 && parsedInitialSaved > parsedSingleTarget
    val singleSavedNegative = !isComposite && parsedInitialSaved < 0.0

    val hasSubGoalOverflow = isComposite && subGoalRows.any { row ->
        val t = row.targetText.replace(',', '.').toDoubleOrNull() ?: 0.0
        val s = row.savedText.replace(',', '.').toDoubleOrNull() ?: 0.0
        s < 0.0 || (t > 0.0 && s > t)
    }

    val parsedSubGoals = subGoalRows.mapNotNull { row ->
        val amount = row.targetText.replace(',', '.').toDoubleOrNull() ?: 0.0
        val saved = (row.savedText.replace(',', '.').toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
        if (row.name.isNotBlank() && amount > 0.0) {
            SubGoalDraft(
                name = row.name.trim(),
                targetAmount = amount,
                initialSaved = saved.coerceAtMost(amount)
            )
        } else {
            null
        }
    }
    val subGoalsTotal = parsedSubGoals.sumOf { it.targetAmount }
    val canSave = name.isNotBlank() && if (isComposite) {
        parsedSubGoals.isNotEmpty() && !hasSubGoalOverflow
    } else {
        parsedSingleTarget > 0.0 && !singleSavedExceedsTarget && !singleSavedNegative
    }

    Scaffold(
        containerColor = BackgroundDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = TextPrimaryDark
                    )
                }
                Column {
                    Text(
                        text = "Nueva Meta",
                        color = TextPrimaryDark,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Define tu objetivo único o con sub-metas",
                        color = TextSecondaryDark,
                        fontSize = 12.sp
                    )
                }
            }

            // Minimalist Photo / Icon picker
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(SurfaceInnerDark)
                                .border(1.dp, BorderDark, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedImageUri != null) {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Foto de la meta",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Formatters.iconForKey(selectedIconKey),
                                    contentDescription = null,
                                    tint = AccentEmerald,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Foto o ícono minimalista",
                                color = TextPrimaryDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    border = BorderStroke(1.dp, BorderDark),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = AccentEmerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Galería", color = TextPrimaryDark, fontSize = 12.sp)
                                }
                                if (selectedImageUri != null) {
                                    TextButton(onClick = { selectedImageUri = null }) {
                                        Text("Usar ícono", color = TextSecondaryDark, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Formatters.iconOptions.forEach { option ->
                            val active = selectedImageUri == null && selectedIconKey == option.key
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) AccentEmerald.copy(alpha = 0.16f) else SurfaceInnerDark)
                                    .border(
                                        1.dp,
                                        if (active) AccentEmerald.copy(alpha = 0.45f) else BorderDark,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedImageUri = null
                                        selectedIconKey = option.key
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = option.label,
                                    tint = if (active) AccentEmerald else TextSecondaryDark,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Goal Name
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la meta") },
                placeholder = { Text("Ej. Laptop, Cauchos o Mi Setup") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AccentEmerald,
                    unfocusedBorderColor = BorderDark,
                    focusedContainerColor = SurfaceDark,
                    unfocusedContainerColor = SurfaceDark,
                    focusedTextColor = TextPrimaryDark,
                    unfocusedTextColor = TextPrimaryDark
                )
            )

            // Category Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sección / Categoría", color = TextSecondaryDark, fontSize = 12.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalCategory.entries.forEach { category ->
                        val active = category == selectedCategory
                        Surface(
                            onClick = {
                                selectedCategory = category
                                if (selectedImageUri == null) {
                                    selectedIconKey = category.defaultIconKey
                                }
                            },
                            color = if (active) AccentEmerald.copy(alpha = 0.14f) else SurfaceDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) AccentEmerald.copy(alpha = 0.45f) else BorderDark
                            )
                        ) {
                            Text(
                                text = category.label,
                                color = if (active) AccentEmerald else TextSecondaryDark,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Currency Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Moneda", color = TextSecondaryDark, fontSize = 12.sp)
                    Text(
                        text = "1 USD = Bs. ${Formatters.formatNumber(bcvRate)}",
                        color = AccentEmerald,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                SegmentedSelector(
                    items = CurrencyType.entries,
                    selected = selectedCurrency,
                    labelFor = { it.code },
                    activeBgFor = { AccentEmerald },
                    activeTextFor = { AccentEmeraldDarkText },
                    onSelect = { selectedCurrency = it }
                )
            }

            // Priority Selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Prioridad", color = TextSecondaryDark, fontSize = 12.sp)
                SegmentedSelector(
                    items = GoalPriority.entries,
                    selected = selectedPriority,
                    labelFor = { it.label },
                    activeBgFor = { priorityColor(it).copy(alpha = 0.22f) },
                    activeTextFor = { priorityColor(it) },
                    onSelect = { selectedPriority = it }
                )
            }

            // Optional Deadline
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tiempo límite (opcional)",
                                color = TextPrimaryDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Déjalo desactivado si no tienes fecha fija",
                                color = TextSecondaryDark,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = hasDeadline,
                            onCheckedChange = { hasDeadline = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = AccentEmeraldDarkText,
                                checkedTrackColor = AccentEmerald,
                                uncheckedThumbColor = TextPrimaryDark,
                                uncheckedTrackColor = TrackDark
                            )
                        )
                    }

                    if (hasDeadline) {
                        val dateText = deadlineDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                        Surface(
                            onClick = { showDatePicker = true },
                            color = SurfaceInnerDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = AccentEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Fecha objetivo: $dateText",
                                        color = TextPrimaryDark,
                                        fontSize = 13.sp
                                    )
                                }
                                Text("Cambiar", color = AccentEmerald, fontSize = 12.sp)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            QuickDaysChip("+30 días") { deadlineDate = LocalDate.now().plusDays(30) }
                            QuickDaysChip("+3 meses") { deadlineDate = LocalDate.now().plusMonths(3) }
                            QuickDaysChip("+6 meses") { deadlineDate = LocalDate.now().plusMonths(6) }
                        }
                    }
                }
            }

            // Composite Goal Toggle
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, BorderDark),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Meta conjunta (con sub-metas)",
                            color = TextPrimaryDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Agrupa varios artículos y suma el total automáticamente",
                            color = TextSecondaryDark,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = isComposite,
                        onCheckedChange = { isComposite = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = AccentEmeraldDarkText,
                            checkedTrackColor = AccentEmerald,
                            uncheckedThumbColor = TextPrimaryDark,
                            uncheckedTrackColor = TrackDark
                        )
                    )
                }
            }

            // Single Goal Amounts OR Sub-goals Editor
            if (!isComposite) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = targetAmountText,
                            onValueChange = { targetAmountText = it },
                            label = { Text("Monto objetivo") },
                            placeholder = { Text("500") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentEmerald,
                                unfocusedBorderColor = BorderDark,
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark,
                                focusedTextColor = TextPrimaryDark,
                                unfocusedTextColor = TextPrimaryDark
                            )
                        )
                        OutlinedTextField(
                            value = initialSavedText,
                            onValueChange = { initialSavedText = it },
                            label = { Text("Ahorro inicial") },
                            placeholder = { Text("0") },
                            singleLine = true,
                            isError = singleSavedExceedsTarget || singleSavedNegative,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentEmerald,
                                unfocusedBorderColor = BorderDark,
                                errorBorderColor = PriorityHigh,
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark,
                                errorContainerColor = SurfaceDark,
                                focusedTextColor = TextPrimaryDark,
                                unfocusedTextColor = TextPrimaryDark
                            )
                        )
                    }
                    if (singleSavedExceedsTarget) {
                        Text(
                            text = "El ahorro inicial no puede superar el monto objetivo (${Formatters.formatMoney(parsedSingleTarget, selectedCurrency)}).",
                            color = PriorityHigh,
                            fontSize = 12.sp
                        )
                    } else if (singleSavedNegative) {
                        Text(
                            text = "El ahorro inicial no puede ser negativo.",
                            color = PriorityHigh,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                Surface(
                    color = SurfaceDark,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, BorderDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sub-metas incluidas",
                                color = TextPrimaryDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    subGoalRows.add(EditableSubGoalRow(nextRowId++, "", "", ""))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = AccentEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Añadir ítem", color = AccentEmerald, fontSize = 12.sp)
                            }
                        }

                        subGoalRows.forEachIndexed { index, row ->
                            val rowTarget = row.targetText.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val rowSaved = row.savedText.replace(',', '.').toDoubleOrNull() ?: 0.0
                            val rowOverflow = rowSaved < 0.0 || (rowTarget > 0.0 && rowSaved > rowTarget)

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = row.name,
                                        onValueChange = { subGoalRows[index] = row.copy(name = it) },
                                        placeholder = { Text("Artículo", fontSize = 12.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.4f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = AccentEmerald,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceInnerDark,
                                            unfocusedContainerColor = SurfaceInnerDark,
                                            focusedTextColor = TextPrimaryDark,
                                            unfocusedTextColor = TextPrimaryDark
                                        )
                                    )
                                    OutlinedTextField(
                                        value = row.targetText,
                                        onValueChange = { subGoalRows[index] = row.copy(targetText = it) },
                                        placeholder = { Text("Costo", fontSize = 12.sp) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = AccentEmerald,
                                            unfocusedBorderColor = BorderDark,
                                            focusedContainerColor = SurfaceInnerDark,
                                            unfocusedContainerColor = SurfaceInnerDark,
                                            focusedTextColor = TextPrimaryDark,
                                            unfocusedTextColor = TextPrimaryDark
                                        )
                                    )
                                    if (subGoalRows.size > 1) {
                                        IconButton(
                                            onClick = { subGoalRows.removeAt(index) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Quitar sub-meta",
                                                tint = TextSecondaryDark,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = row.savedText,
                                    onValueChange = { subGoalRows[index] = row.copy(savedText = it) },
                                    placeholder = { Text("Abono inicial opcional (máx. el costo)", fontSize = 11.sp) },
                                    singleLine = true,
                                    isError = rowOverflow,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AccentEmerald,
                                        unfocusedBorderColor = BorderDark,
                                        errorBorderColor = PriorityHigh,
                                        focusedContainerColor = SurfaceInnerDark,
                                        unfocusedContainerColor = SurfaceInnerDark,
                                        errorContainerColor = SurfaceInnerDark,
                                        focusedTextColor = TextPrimaryDark,
                                        unfocusedTextColor = TextPrimaryDark
                                    )
                                )
                                if (rowOverflow) {
                                    Text(
                                        text = "El abono inicial no puede superar el costo de esta sub-meta.",
                                        color = PriorityHigh,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = BorderDark)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total calculado", color = TextSecondaryDark, fontSize = 12.sp)
                            Text(
                                text = Formatters.formatMoney(subGoalsTotal, selectedCurrency),
                                color = AccentEmerald,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Save Button
            Button(
                onClick = {
                    onSaveGoal(
                        name,
                        selectedCategory,
                        selectedCurrency,
                        selectedPriority,
                        if (hasDeadline) deadlineDate.toEpochDay() else null,
                        if (isComposite) subGoalsTotal else parsedSingleTarget,
                        if (isComposite) 0.0 else parsedInitialSaved,
                        selectedIconKey,
                        selectedImageUri,
                        isComposite,
                        parsedSubGoals
                    )
                },
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentEmerald,
                    contentColor = AccentEmeraldDarkText,
                    disabledContainerColor = TrackDark,
                    disabledContentColor = TextSecondaryDark
                )
            ) {
                Text(
                    text = "Guardar meta",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = deadlineDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            deadlineDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar", color = AccentEmerald, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar", color = TextSecondaryDark)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun <T> SegmentedSelector(
    items: List<T>,
    selected: T,
    labelFor: (T) -> String,
    activeBgFor: (T) -> Color,
    activeTextFor: (T) -> Color,
    onSelect: (T) -> Unit
) {
    Surface(
        color = SurfaceDark,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, BorderDark),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val active = item == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) activeBgFor(item) else Color.Transparent)
                        .clickable { onSelect(item) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labelFor(item),
                        color = if (active) activeTextFor(item) else TextSecondaryDark,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickDaysChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = SurfaceInnerDark,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Text(
            text = label,
            color = TextSecondaryDark,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
