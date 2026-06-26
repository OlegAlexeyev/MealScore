package de.htw.mealscore.ui.screens.meal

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.Meal
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.ui.components.CategoryChip
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.PrimaryActionCard
import de.htw.mealscore.ui.components.ScoreCircle
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.components.SearchField
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun MealListScreen(
    viewModel: MealViewModel,
    onCreateMeal: () -> Unit,
    onOpenHome: () -> Unit,
    onBack: () -> Unit,
    onOpenFoods: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var editingMeal by remember { mutableStateOf<Meal?>(null) }

    Scaffold(
        bottomBar = {
            MealScoreBottomBar(
                currentRoute = MealScoreRoutes.MEALS,
                onHome = onOpenHome,
                onFoods = onOpenFoods,
                onMeals = {},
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
                ScreenHeader(title = "Gerichte verwalten", onBack = onBack)
                SearchField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = "Gerichte suchen",
                )
            }
            item {
                PrimaryActionCard(text = "Neues Gericht", onClick = onCreateMeal)
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CategoryChip("Alle", uiState.selectedCategory == null) { viewModel.selectCategory(null) }
                    MealCategory.entries.forEach { category ->
                        CategoryChip(category.displayName, uiState.selectedCategory == category) {
                            viewModel.selectCategory(category)
                        }
                    }
                }
            }
            if (uiState.meals.isEmpty()) {
                item {
                    MealScoreCard {
                        Text("Noch keine Gerichte gespeichert.")
                        Text("Erstelle ein Gericht und speichere es lokal.")
                    }
                }
            } else {
                items(uiState.meals, key = { it.id }) { meal ->
                    MealCard(meal = meal, onClick = { editingMeal = meal })
                }
            }
            uiState.errorMessage?.let { message ->
                item { Text(message, color = MaterialTheme.colorScheme.error) }
            }
        }
    }

    editingMeal?.let { meal ->
        MealEditDialog(
            meal = meal,
            onDismiss = { editingMeal = null },
            onArchive = {
                viewModel.archiveMeal(meal.id)
                editingMeal = null
            },
            onSave = { name, category, notes, isPublic ->
                viewModel.saveMeal(meal, name, category, notes, isPublic)
                editingMeal = null
            },
        )
    }
}

@Composable
private fun MealCard(
    meal: Meal,
    onClick: () -> Unit,
) {
    MealScoreCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(Icons.Default.Restaurant, tint = MealScoreGreen, background = MealScoreSoftGreen)
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(meal.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(meal.category.displayName, color = Color(0xFF5C6880))
                Text("Eigenes Gericht", color = MealScoreGreen)
            }
            ScoreCircle(score = (meal.lastScore ?: 0.0) * 10)
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun MealEditDialog(
    meal: Meal,
    onDismiss: () -> Unit,
    onArchive: () -> Unit,
    onSave: (String, MealCategory, String, Boolean) -> Unit,
) {
    var name by remember(meal) { mutableStateOf(meal.name) }
    var category by remember(meal) { mutableStateOf(meal.category) }
    var notes by remember(meal) { mutableStateOf(meal.notes) }
    var isPublic by remember(meal) { mutableStateOf(meal.isPublic) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gericht bearbeiten") },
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
                        MealCategory.entries.forEach { option ->
                            CategoryChip(option.displayName, category == option) { category = option }
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Notizen / Zubereitung") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                    )
                }
                item {
                    Text(
                        "Zutaten: ${if (meal.ingredients.isEmpty()) "Noch keine Zutaten gespeichert." else meal.ingredients.joinToString { it.foodItem.name }}",
                        color = Color(0xFF5C6880),
                    )
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isPublic, onCheckedChange = { isPublic = it })
                        Text("Darf synchronisiert/geteilt werden")
                    }
                    Text("Nur eigene Gerichte bearbeitbar.", color = Color(0xFF667085))
                }
                error?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.trim().isBlank()) {
                        error = "Gerichtsname darf nicht leer sein."
                    } else {
                        onSave(name, category, notes, isPublic)
                    }
                },
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            Row {
                OutlinedButton(onClick = onArchive) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Text("Archivieren")
                }
                TextButton(onClick = onDismiss) {
                    Text("Abbrechen")
                }
            }
        },
    )
}
