package de.htw.mealscore.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RoomService
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.MealScoreLogo
import de.htw.mealscore.ui.components.SectionTitle
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreNavy
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenSettings: () -> Unit,
    onOpenFoods: () -> Unit,
    onCreateMeal: () -> Unit,
    onOpenMeals: () -> Unit,
    onOpenSync: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = {
            MealScoreBottomBar(
                currentRoute = MealScoreRoutes.HOME,
                onHome = {},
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MealScoreLogo(modifier = Modifier.weight(1f))
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Einstellungen", tint = MealScoreNavy)
                    }
                }
            }
            item {
                MealScoreCard(onClick = onOpenSettings) {
                    Text("Aktuelles Ziel", color = MealScoreBlue, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.Balance, tint = MealScoreBlue, background = MealScoreSoftBlue)
                        Column(modifier = Modifier.weight(1f).padding(start = 18.dp)) {
                            Text(
                                uiState.currentGoal.displayName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                "Dieses Zielprofil beeinflusst spätere Bewertungen und Empfehlungen.",
                                color = Color(0xFF4D5C73),
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MealScoreNavy)
                    }
                }
            }
            item {
                SectionTitle("Was möchtest du tun?")
                HomeActionCard(
                    title = "Lebensmittel verwalten",
                    subtitle = "Lebensmittel suchen, entdecken und in deiner Liste speichern.",
                    icon = Icons.Default.Restaurant,
                    tint = MealScoreGreen,
                    background = MealScoreSoftGreen,
                    onClick = onOpenFoods,
                )
            }
            item {
                HomeActionCard(
                    title = "Gericht erstellen & bewerten",
                    subtitle = "Zutaten hinzufügen, Gericht bewerten und MealScore berechnen.",
                    icon = Icons.Default.Restaurant,
                    tint = MealScoreBlue,
                    background = MealScoreSoftBlue,
                    onClick = onCreateMeal,
                )
            }
            item {
                HomeActionCard(
                    title = "Gerichte verwalten",
                    subtitle = "Deine erstellten Gerichte ansehen, bearbeiten und vergleichen.",
                    icon = Icons.Default.RoomService,
                    tint = Color(0xFF7047B5),
                    background = Color(0xFFF1EAFE),
                    onClick = onOpenMeals,
                )
            }
            item {
                MealScoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.Lightbulb, tint = MealScoreGreen, background = MealScoreSoftGreen)
                        Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                            Text("Tipp des Tages", color = MealScoreGreen, fontWeight = FontWeight.Bold)
                            Text(uiState.tipOfTheDay, color = Color(0xFF3D4960))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, tint = MealScoreGreen)
                            Text("Tipp-Shuffle", color = MealScoreGreen, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    onClick: () -> Unit,
) {
    MealScoreCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, tint = tint, background = background)
            Column(modifier = Modifier.weight(1f).padding(start = 18.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF4D5C73))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MealScoreNavy)
        }
    }
}
