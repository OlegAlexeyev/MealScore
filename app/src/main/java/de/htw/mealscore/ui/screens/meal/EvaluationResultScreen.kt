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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.domain.model.EvaluationResult
import de.htw.mealscore.ui.components.IconBubble
import de.htw.mealscore.ui.components.MealScoreCard
import de.htw.mealscore.ui.components.ScreenHeader
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun EvaluationResultScreen(
    viewModel: MealCreateViewModel,
    onBack: () -> Unit,
    onOpenMeals: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val result = uiState.evaluationResult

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
                ScreenHeader(title = "Score von Gericht", onBack = onBack)
                if (result == null) {
                    MealScoreCard {
                        Text("Noch keine Bewertung vorhanden.", fontWeight = FontWeight.Bold)
                        Text("Gehe zurück, prüfe Name und Zutaten und starte die Bewertung erneut.")
                    }
                } else {
                    ResultSummaryCard(result)
                }
            }
            if (result != null) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ScoreMiniCard("Protein", result.proteinScore.formatScore(), Icons.Default.Balance, Modifier.weight(1f))
                        ScoreMiniCard("Kalorien", result.calorieScore.formatScore(), Icons.Default.LocalFireDepartment, Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ScoreMiniCard("Makros", result.macroScore.formatScore(), Icons.Default.PieChart, Modifier.weight(1f))
                        ScoreMiniCard("Balance", result.balanceScore.formatScore(), Icons.Default.Balance, Modifier.weight(1f))
                    }
                }
                item {
                    MealScoreCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Default.TipsAndUpdates, tint = MealScoreGreen, background = MealScoreSoftGreen)
                            Column(modifier = Modifier.padding(start = 14.dp)) {
                                Text("Tipps / Erklärung", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                result.tips.forEach { tip -> Text("• $tip") }
                            }
                        }
                    }
                }
                item {
                    MealScoreCard {
                        Text("Nährwerte gesamt", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${result.totalKcal.formatNumber()} kcal")
                        Text("${result.totalProtein.formatNumber()} g Protein")
                        Text("${result.totalCarbs.formatNumber()} g Kohlenhydrate")
                        Text("${result.totalFat.formatNumber()} g Fett")
                        Text("${result.totalFiber.formatNumber()} g Ballaststoffe")
                    }
                }
            }
            uiState.errorMessage?.let { message ->
                item { Text(message, color = MaterialTheme.colorScheme.error) }
            }
            item {
                OutlinedButton(
                    onClick = {
                        viewModel.clearDraft()
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Text("Nicht speichern")
                }
                Button(
                    onClick = {
                        viewModel.saveDraftMealLocally()
                        viewModel.clearDraft()
                        onOpenMeals()
                    },
                    enabled = result != null,
                    modifier = Modifier.fillMaxWidth().height(54.dp).padding(top = 8.dp),
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Text("Lokal speichern")
                }
                Button(
                    onClick = {
                        viewModel.saveDraftMealWithSyncFlag()
                        viewModel.clearDraft()
                        onOpenMeals()
                    },
                    enabled = result != null,
                    modifier = Modifier.fillMaxWidth().height(54.dp).padding(top = 8.dp),
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Text("Lokal + Sync")
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ResultSummaryCard(result: EvaluationResult) {
    MealScoreCard {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            IconBubble(Icons.Default.CheckCircle, tint = MealScoreBlue, background = MealScoreSoftBlue)
            Text(
                result.overallScore.formatScore(),
                style = MaterialTheme.typography.displayLarge,
                color = MealScoreBlue,
                fontWeight = FontWeight.Bold,
            )
            Text(result.label(), color = MealScoreBlue, fontWeight = FontWeight.Bold)
            Text("Bewertung aus den aktuellen Zutaten und deinem Zielprofil.")
        }
    }
}

@Composable
private fun ScoreMiniCard(
    title: String,
    score: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    MealScoreCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, fontWeight = FontWeight.Bold)
            Icon(icon, contentDescription = null, tint = MealScoreGreen)
            Text(score, style = MaterialTheme.typography.headlineSmall, color = MealScoreGreen, fontWeight = FontWeight.Bold)
        }
    }
}

private fun EvaluationResult.label(): String =
    when {
        overallScore >= 8.0 -> "sehr gut"
        overallScore >= 6.0 -> "gut"
        overallScore >= 4.0 -> "okay"
        else -> "verbesserbar"
    }

private fun Double.formatScore(): String =
    "%.1f".format(this)

private fun Double.formatNumber(): String =
    if (this % 1.0 == 0.0) toInt().toString() else "%.1f".format(this)
