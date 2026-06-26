package de.htw.mealscore.ui.screens.food

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.domain.model.FoodSourceType
import de.htw.mealscore.ui.components.CategoryChip
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.MealScoreLogo
import de.htw.mealscore.ui.components.PrimaryActionCard
import de.htw.mealscore.ui.components.SearchField
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun FoodListScreen(
    viewModel: FoodViewModel,
    onOpenSettings: () -> Unit,
    onOpenHome: () -> Unit,
    onBack: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var editingFood by remember { mutableStateOf<FoodItem?>(null) }
    var showFoodDialog by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            MealScoreBottomBar(
                currentRoute = MealScoreRoutes.FOODS,
                onHome = onOpenHome,
                onFoods = {},
                onMeals = onOpenMeals,
                onSync = onOpenSync,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                ScreenHeader(title = "Lebensmittel", onBack = onBack, onSettings = onOpenSettings)
                MealScoreLogo()
            }
            item {
                SearchField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = "Lebensmittel suchen",
                )
            }
            item {
                PrimaryActionCard(
                    text = "Neues Lebensmittel",
                    onClick = {
                        editingFood = null
                        showFoodDialog = true
                    },
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CategoryChip(
                        text = "Alle",
                        selected = uiState.selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                    )
                    FoodCategory.entries.forEach { category ->
                        CategoryChip(
                            text = category.displayName,
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                        )
                    }
                }
            }
            if (uiState.foods.isEmpty()) {
                item {
                    MealScoreCard {
                        Text("Noch keine Lebensmittel sichtbar.")
                        Text("Seed-Daten werden beim ersten App-Start importiert.")
                    }
                }
            } else {
                items(uiState.foods, key = { it.id }) { food ->
                    FoodCard(
                        food = food,
                        onClick = {
                            editingFood = food
                            showFoodDialog = true
                        },
                    )
                }
            }
            uiState.errorMessage?.let { message ->
                item {
                    Text(message, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (showFoodDialog) {
        FoodEditDialog(
            food = editingFood,
            onDismiss = { showFoodDialog = false },
            onArchive = { food ->
                viewModel.archiveFood(food.id)
                showFoodDialog = false
            },
            onSave = { draft ->
                viewModel.saveFood(
                    name = draft.name,
                    category = draft.category,
                    kcalPer100g = draft.kcalPer100g,
                    proteinPer100g = draft.proteinPer100g,
                    carbsPer100g = draft.carbsPer100g,
                    fatPer100g = draft.fatPer100g,
                    fiberPer100g = draft.fiberPer100g,
                    isPublic = draft.isPublic,
                    existingFood = editingFood,
                )
                showFoodDialog = false
            },
        )
    }
}

@Composable
private fun FoodCard(
    food: FoodItem,
    onClick: () -> Unit,
) {
    MealScoreCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(
                icon = Icons.Default.Restaurant,
                tint = if (food.category == FoodCategory.FRUIT || food.category == FoodCategory.VEGETABLE) MealScoreGreen else MealScoreBlue,
                background = if (food.category == FoodCategory.FRUIT || food.category == FoodCategory.VEGETABLE) MealScoreSoftGreen else MealScoreSoftBlue,
            )
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(food.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(food.category.displayName, color = Color(0xFF5C6880))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    Text("${food.kcalPer100g.toInt()} kcal", color = MealScoreGreen)
                    food.tags.take(2).forEach { tag ->
                        Text(tag, color = MealScoreBlue)
                    }
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun FoodEditDialog(
    food: FoodItem?,
    onDismiss: () -> Unit,
    onArchive: (FoodItem) -> Unit,
    onSave: (FoodItemDraft) -> Unit,
) {
    var name by remember(food) { mutableStateOf(food?.name ?: "") }
    var category by remember(food) { mutableStateOf(food?.category ?: FoodCategory.OTHER) }
    var kcal by remember(food) { mutableStateOf(food?.kcalPer100g?.toDisplayNumber() ?: "") }
    var protein by remember(food) { mutableStateOf(food?.proteinPer100g?.toDisplayNumber() ?: "") }
    var carbs by remember(food) { mutableStateOf(food?.carbsPer100g?.toDisplayNumber() ?: "") }
    var fat by remember(food) { mutableStateOf(food?.fatPer100g?.toDisplayNumber() ?: "") }
    var fiber by remember(food) { mutableStateOf(food?.fiberPer100g?.toDisplayNumber() ?: "") }
    var isPublic by remember(food) { mutableStateOf(food?.isPublic ?: false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (food == null) "Neues Lebensmittel" else "Lebensmittel bearbeiten") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    Text("Kategorie", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FoodCategory.entries.forEach { option ->
                            CategoryChip(option.displayName, category == option) { category = option }
                        }
                    }
                }
                item {
                    Text("Nährwerte pro 100 g", fontWeight = FontWeight.Bold, color = MealScoreGreen)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberField("kcal", kcal, { kcal = it }, Modifier.weight(1f))
                        NumberField("Protein", protein, { protein = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        NumberField("Kohlenhydrate", carbs, { carbs = it }, Modifier.weight(1f))
                        NumberField("Fett", fat, { fat = it }, Modifier.weight(1f))
                    }
                    NumberField("Ballaststoffe optional", fiber, { fiber = it }, Modifier.fillMaxWidth().padding(top = 8.dp))
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPublic, onCheckedChange = { isPublic = it })
                        Text("Darf synchronisiert/geteilt werden")
                    }
                    Text(
                        if (food?.sourceType == FoodSourceType.PREDEFINED) {
                            "Vordefinierte Lebensmittel sind nur eingeschränkt bearbeitbar."
                        } else {
                            "Nur eigene Lebensmittel bearbeitbar."
                        },
                        color = Color(0xFF667085),
                    )
                }
                error?.let {
                    item { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedKcal = kcal.toDoubleOrNullGerman()
                    val parsedProtein = protein.toDoubleOrNullGerman()
                    val parsedCarbs = carbs.toDoubleOrNullGerman()
                    val parsedFat = fat.toDoubleOrNullGerman()
                    if (name.trim().isBlank()) {
                        error = "Name darf nicht leer sein."
                    } else if (listOf(parsedKcal, parsedProtein, parsedCarbs, parsedFat).any { it == null }) {
                        error = "Bitte kcal, Protein, Kohlenhydrate und Fett als Zahlen eingeben."
                    } else {
                        onSave(
                            FoodItemDraft(
                                name = name.trim(),
                                category = category,
                                kcalPer100g = parsedKcal!!,
                                proteinPer100g = parsedProtein!!,
                                carbsPer100g = parsedCarbs!!,
                                fatPer100g = parsedFat!!,
                                fiberPer100g = fiber.toDoubleOrNullGerman() ?: 0.0,
                                isPublic = isPublic,
                            ),
                        )
                    }
                },
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            Row {
                if (food != null && food.isUserCreated) {
                    OutlinedButton(onClick = { onArchive(food) }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("Archivieren")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Abbrechen")
                }
            }
        },
    )
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}

private data class FoodItemDraft(
    val name: String,
    val category: FoodCategory,
    val kcalPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val fiberPer100g: Double,
    val isPublic: Boolean,
)

private fun String.toDoubleOrNullGerman(): Double? =
    trim().replace(',', '.').toDoubleOrNull()

private fun Double.toDisplayNumber(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString().replace('.', ',')
