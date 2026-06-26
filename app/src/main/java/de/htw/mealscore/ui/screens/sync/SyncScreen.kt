package de.htw.mealscore.ui.screens.sync

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreBottomBar
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.screens.settings.SettingsViewModel
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun SyncScreen(
    viewModel: SettingsViewModel,
    onOpenHome: () -> Unit,
    onBack: () -> Unit,
    onOpenFoods: () -> Unit,
    onOpenMeals: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        bottomBar = {
            MealScoreBottomBar(
                currentRoute = MealScoreRoutes.SYNC,
                onHome = onOpenHome,
                onFoods = onOpenFoods,
                onMeals = onOpenMeals,
                onSync = {},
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
                ScreenHeader(title = "Synchronisation", onBack = onBack)
                MealScoreCard {
                    IconBubble(Icons.Default.CloudDone, tint = MealScoreGreen, background = MealScoreSoftGreen)
                    Text("Server-Adresse", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(uiState.serverBaseUrl)
                    Text("Letzte Synchronisation: ${if (uiState.lastSyncAt == 0L) "Noch nie" else "Gespeichert"}")
                }
            }
            item {
                MealScoreCard {
                    IconBubble(Icons.Default.Info, tint = MealScoreBlue, background = MealScoreSoftBlue)
                    Text("Synchronisationsstatus", fontWeight = FontWeight.Bold)
                    Text("Öffentliche, geänderte Lebensmittel und Gerichte werden mit dem eingestellten Server abgeglichen.")
                }
            }
            item {
                Button(
                    onClick = viewModel::syncNow,
                    enabled = !uiState.isSyncing,
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                ) {
                    IconBubble(Icons.Default.CloudSync, tint = MealScoreBlue, background = MealScoreSoftBlue)
                    Text(if (uiState.isSyncing) "Synchronisiere..." else "Jetzt synchronisieren")
                }
                uiState.syncMessage?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
            }
        }
    }
}
