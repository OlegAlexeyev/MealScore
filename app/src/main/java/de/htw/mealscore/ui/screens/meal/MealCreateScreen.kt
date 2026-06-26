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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.MealCategory
import de.htw.mealscore.ui.components.CategoryChip
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.PrimaryActionCard
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.components.SectionTitle
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreSoftBlue

@Composable
fun MealCreateScreen(
    viewModel: MealCreateViewModel,
    onBack: () -> Unit,
    onAddIngredient: () -> Unit,
    onEvaluate: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenFoods: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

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
                ScreenHeader(title = "Gericht erstellen", onBack = onBack)
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = viewModel::updateName,
                    label = { Text("Name des Gerichts") },
                    placeholder = { Text("z. B. Gemüsepfanne mit Quinoa") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Text(
                    text = "Kategorie",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MealCategory.entries.forEach { category ->
                        CategoryChip(
                            text = category.displayName,
                            selected = uiState.category == category,
                            onClick = { viewModel.updateCategory(category) },
                        )
                    }
                }
            }
            item {
                SectionTitle("Zutaten")
                PrimaryActionCard(text = "Zutat hinzufügen", onClick = onAddIngredient)
            }
            if (uiState.ingredients.isEmpty()) {
                item {
                    MealScoreCard {
                        Text("Noch keine Zutaten hinzugefügt.")
                        Text("Füge mindestens eine Zutat hinzu, damit das Gericht bewertet werden kann.")
                    }
                }
            } else {
                itemsIndexed(uiState.ingredients) { index, ingredient ->
                    MealScoreCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Default.Restaurant, tint = MealScoreBlue, background = MealScoreSoftBlue)
                            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                                Text(ingredient.foodItem.name, fontWeight = FontWeight.Bold)
                                Text("${ingredient.amount.toInt()} g", color = Color(0xFF5C6880))
                            }
                            IconButton(onClick = { viewModel.removeIngredient(index) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Zutat entfernen")
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        viewModel.evaluateDraftMeal()
                        onEvaluate()
                    },
                    enabled = uiState.name.isNotBlank() && uiState.ingredients.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                ) {
                    Icon(Icons.Default.Balance, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Gericht bewerten", style = MaterialTheme.typography.titleMedium)
                }
                uiState.errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}
