package de.htw.mealscore.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.UserGoal
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.components.SectionTitle
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                ScreenHeader(title = "Einstellungen", onBack = onBack)
            }
            item {
                SectionTitle("Zielprofil")
                Text("Wähle dein Zielprofil. Dies beeinflusst Empfehlungen und Auswertungen.")
            }
            items(UserGoal.entries.size) { index ->
                val goal = UserGoal.entries[index]
                GoalCard(
                    goal = goal,
                    selected = goal == uiState.currentGoal,
                    onClick = { viewModel.changeGoal(goal) },
                )
            }
            item {
                SectionTitle("Synchronisation & Daten")
                MealScoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.CloudSync, tint = MealScoreGreen, background = MealScoreSoftGreen)
                        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                            Text("Jetzt synchronisieren", fontWeight = FontWeight.Bold)
                            Text(uiState.syncMessage ?: "Daten mit dem Server abgleichen")
                        }
                        Button(onClick = viewModel::syncNow, enabled = !uiState.isSyncing) {
                            Text(if (uiState.isSyncing) "Sync..." else "Start")
                        }
                    }
                }
            }
            item {
                MealScoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.Download, tint = MealScoreGreen, background = MealScoreSoftGreen)
                        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                            Text("Import / Export", fontWeight = FontWeight.Bold)
                            Text(uiState.importExportMessage ?: "JSON anzeigen, kopieren oder Beispiel-JSON importieren.")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = viewModel::exportFoods,
                            enabled = !uiState.isImportExportBusy,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Foods exportieren")
                        }
                        Button(
                            onClick = viewModel::exportMeals,
                            enabled = !uiState.isImportExportBusy,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Meals exportieren")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.importExportJson,
                        onValueChange = viewModel::updateImportExportJson,
                        label = { Text("JSON Import / Export") },
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        minLines = 5,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = viewModel::importFoods,
                            enabled = !uiState.isImportExportBusy && uiState.importExportJson.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Foods importieren")
                        }
                        Button(
                            onClick = viewModel::importMeals,
                            enabled = !uiState.isImportExportBusy && uiState.importExportJson.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Meals importieren")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = viewModel::fillExampleFoodJson,
                        enabled = !uiState.isImportExportBusy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Beispiel-JSON einfügen")
                    }
                }
            }
            item {
                MealScoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.CloudDone, tint = MealScoreGreen, background = MealScoreSoftGreen)
                        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                            Text("Server-Synchronisation", fontWeight = FontWeight.Bold)
                            Text("Letzte Synchronisation: ${formatSync(uiState.lastSyncAt)}")
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.serverBaseUrl,
                        onValueChange = viewModel::updateServerBaseUrl,
                        label = { Text("Server-Adresse") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                }
            }
            item {
                SectionTitle("Allgemein")
                MealScoreCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Default.Info, tint = MealScoreBlue, background = MealScoreSoftBlue)
                        Column(modifier = Modifier.padding(start = 14.dp)) {
                            Text("Hinweise & Disclaimer", fontWeight = FontWeight.Bold)
                            Text("MealScore ist keine medizinische Ernährungsberatung.")
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: UserGoal,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val icon = when (goal) {
        UserGoal.BALANCED -> Icons.Default.Balance
        UserGoal.WEIGHT_LOSS -> Icons.Default.LocalFireDepartment
        UserGoal.MUSCLE_GAIN -> Icons.Default.FitnessCenter
        UserGoal.HIGH_PROTEIN -> Icons.Default.Restaurant
    }
    val background = if (selected) MealScoreSoftGreen else Color.White
    MealScoreCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon = icon, tint = if (selected) MealScoreGreen else MealScoreBlue, background = background)
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(goal.displayName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(goalDescription(goal), color = Color(0xFF5C6880))
            }
            Text(if (selected) "✓" else "›", color = if (selected) MealScoreGreen else Color.Gray, fontWeight = FontWeight.Bold)
        }
    }
}

private fun goalDescription(goal: UserGoal): String =
    when (goal) {
        UserGoal.BALANCED -> "Für eine gesunde, ausgewogene Ernährung"
        UserGoal.WEIGHT_LOSS -> "Für ein Kaloriendefizit und Gewichtsreduktion"
        UserGoal.MUSCLE_GAIN -> "Für mehr Muskelmasse und Performance"
        UserGoal.HIGH_PROTEIN -> "Für eine eiweißreiche Ernährung"
    }

private fun formatSync(lastSyncAt: Long): String =
    if (lastSyncAt <= 0L) "Noch nie" else "Gespeichert"
