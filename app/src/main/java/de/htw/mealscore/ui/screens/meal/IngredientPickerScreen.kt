package de.htw.mealscore.ui.screens.meal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.FoodCategory
import de.htw.mealscore.domain.model.FoodItem
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.MealScoreLogo
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.components.SearchField
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.screens.food.FoodViewModel
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreSoftBlue

@Composable
fun IngredientPickerScreen(
    viewModel: FoodViewModel,
    mealCreateViewModel: MealCreateViewModel,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenFoods: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }

    Scaffold(
        bottomBar = {
            MealScoreBottomBar(
                currentRoute = MealScoreRoutes.MEAL_CREATE,
                onHome = onOpenHome,
                onFoods = onOpenFoods,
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
                MealScoreLogo()
                ScreenHeader(title = "Zutat hinzufügen", onBack = onBack)
                SearchField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    placeholder = "Zutat suchen, z. B. Hähnchen, Reis, Brokkoli ...",
                )
            }
            if (uiState.searchQuery.isBlank() && uiState.selectedCategory == null) {
                item {
                    Text("Oder wähle eine Kategorie aus, um loszulegen.", color = Color(0xFF5C6880))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.height(440.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(FoodCategory.entries.filter { it != FoodCategory.OTHER }) { category ->
                            MealScoreCard(onClick = { viewModel.selectCategory(category) }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconBubble(Icons.Default.Restaurant, tint = MealScoreBlue, background = MealScoreSoftBlue)
                                    Spacer(Modifier.height(12.dp))
                                    Text(category.displayName, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Text(
                        text = uiState.selectedCategory?.let { "Kategorie: ${it.displayName}" } ?: "Suchergebnisse",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(uiState.foods, key = { it.id }) { food ->
                    MealScoreCard(onClick = { selectedFood = food }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Default.Restaurant, tint = MealScoreBlue, background = MealScoreSoftBlue)
                            Column(modifier = Modifier.padding(start = 16.dp)) {
                                Text(food.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("${food.kcalPer100g.toInt()} kcal / 100 g", color = Color(0xFF5C6880))
                                Text("Antippen, Menge eingeben und übernehmen.", color = MealScoreBlue)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedFood?.let { food ->
        IngredientAmountDialog(
            food = food,
            onDismiss = { selectedFood = null },
            onConfirm = { amount ->
                mealCreateViewModel.addIngredient(food, amount)
                selectedFood = null
                onBack()
            },
        )
    }
}

@Composable
private fun IngredientAmountDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit,
) {
    var amountText by remember(food) { mutableStateOf("100") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${food.name} hinzufügen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Gib die Menge in Gramm ein. Die Nährwerte werden daraus für das Gericht berechnet.")
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Menge in g") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNullGerman()
                    if (amount == null || amount <= 0.0) {
                        error = "Bitte eine Menge größer als 0 g eingeben."
                    } else {
                        onConfirm(amount)
                    }
                },
            ) {
                Text("Übernehmen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        },
    )
}

private fun String.toDoubleOrNullGerman(): Double? =
    trim().replace(',', '.').toDoubleOrNull()
