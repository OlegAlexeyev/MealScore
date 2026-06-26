package de.htw.mealscore.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import de.htw.mealscore.MealScoreAppContainer
import de.htw.mealscore.ui.navigation.MealScoreNavGraph

@Composable
fun MealScoreApp() {
    val context = LocalContext.current
    val appContainer = remember { MealScoreAppContainer(context) }
    val navController = rememberNavController()

    LaunchedEffect(appContainer) {
        appContainer.seedDataImporter.importInitialFoodsIfEmpty(
            context = context,
            database = appContainer.database,
        )
    }

    MealScoreNavGraph(
        navController = navController,
        appContainer = appContainer,
    )
}
