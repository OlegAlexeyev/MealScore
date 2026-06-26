package de.htw.mealscore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import de.htw.mealscore.ui.MealScoreApp
import de.htw.mealscore.ui.theme.MealScoreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MealScoreTheme {
                MealScoreApp()
            }
        }
    }
}
