package de.htw.mealscore.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import de.htw.mealscore.MealScoreAppContainer
import de.htw.mealscore.ui.screens.food.FoodListScreen
import de.htw.mealscore.ui.screens.home.HomeScreen
import de.htw.mealscore.ui.screens.meal.EvaluationResultScreen
import de.htw.mealscore.ui.screens.meal.IngredientPickerScreen
import de.htw.mealscore.ui.screens.meal.MealCreateScreen
import de.htw.mealscore.ui.screens.meal.MealCreateViewModel
import de.htw.mealscore.ui.screens.meal.MealListScreen
import de.htw.mealscore.ui.screens.settings.SettingsScreen
import de.htw.mealscore.ui.screens.sync.SyncScreen

@Composable
fun MealScoreNavGraph(
    navController: NavHostController,
    appContainer: MealScoreAppContainer,
) {
    val sharedMealCreateViewModel: MealCreateViewModel =
        viewModel(key = "shared_meal_create", factory = appContainer.mealCreateViewModelFactory())

    NavHost(
        navController = navController,
        startDestination = MealScoreRoutes.HOME,
    ) {
        composable(MealScoreRoutes.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = appContainer.homeViewModelFactory()),
                onOpenSettings = { navController.navigate(MealScoreRoutes.SETTINGS) },
                onOpenFoods = { navController.navigate(MealScoreRoutes.FOODS) },
                onCreateMeal = { navController.navigate(MealScoreRoutes.MEAL_CREATE) },
                onOpenMeals = { navController.navigate(MealScoreRoutes.MEALS) },
                onOpenSync = { navController.navigate(MealScoreRoutes.SYNC) },
            )
        }
        composable(MealScoreRoutes.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel(factory = appContainer.settingsViewModelFactory()),
                onBack = { navController.popBackStack() },
            )
        }
        composable(MealScoreRoutes.FOODS) {
            FoodListScreen(
                viewModel = viewModel(factory = appContainer.foodViewModelFactory()),
                onOpenSettings = { navController.navigate(MealScoreRoutes.SETTINGS) },
                onOpenHome = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onBack = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onOpenMeals = { navController.navigateTopLevel(MealScoreRoutes.MEALS) },
                onOpenSync = { navController.navigateTopLevel(MealScoreRoutes.SYNC) },
            )
        }
        composable(MealScoreRoutes.MEALS) {
            MealListScreen(
                viewModel = viewModel(factory = appContainer.mealViewModelFactory()),
                onCreateMeal = { navController.navigate(MealScoreRoutes.MEAL_CREATE) },
                onOpenHome = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onBack = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onOpenFoods = { navController.navigateTopLevel(MealScoreRoutes.FOODS) },
                onOpenSync = { navController.navigateTopLevel(MealScoreRoutes.SYNC) },
            )
        }
        composable(MealScoreRoutes.MEAL_CREATE) {
            MealCreateScreen(
                viewModel = sharedMealCreateViewModel,
                onBack = { navController.popBackStack() },
                onAddIngredient = { navController.navigate(MealScoreRoutes.INGREDIENT_PICKER) },
                onEvaluate = { navController.navigate(MealScoreRoutes.EVALUATION_RESULT) },
                onOpenHome = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onOpenFoods = { navController.navigateTopLevel(MealScoreRoutes.FOODS) },
                onOpenMeals = { navController.navigateTopLevel(MealScoreRoutes.MEALS) },
                onOpenSync = { navController.navigateTopLevel(MealScoreRoutes.SYNC) },
            )
        }
        composable(MealScoreRoutes.INGREDIENT_PICKER) {
            IngredientPickerScreen(
                viewModel = viewModel(factory = appContainer.foodViewModelFactory()),
                mealCreateViewModel = sharedMealCreateViewModel,
                onBack = { navController.popBackStack() },
                onOpenHome = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onOpenFoods = { navController.navigateTopLevel(MealScoreRoutes.FOODS) },
                onOpenMeals = { navController.navigateTopLevel(MealScoreRoutes.MEALS) },
                onOpenSync = { navController.navigateTopLevel(MealScoreRoutes.SYNC) },
            )
        }
        composable(MealScoreRoutes.EVALUATION_RESULT) {
            EvaluationResultScreen(
                viewModel = sharedMealCreateViewModel,
                onBack = { navController.popBackStack() },
                onOpenMeals = { navController.navigateTopLevel(MealScoreRoutes.MEALS) },
            )
        }
        composable(MealScoreRoutes.SYNC) {
            SyncScreen(
                viewModel = viewModel(factory = appContainer.settingsViewModelFactory()),
                onOpenHome = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onBack = { navController.navigateTopLevel(MealScoreRoutes.HOME) },
                onOpenFoods = { navController.navigateTopLevel(MealScoreRoutes.FOODS) },
                onOpenMeals = { navController.navigateTopLevel(MealScoreRoutes.MEALS) },
            )
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = route != MealScoreRoutes.HOME
    }
}
