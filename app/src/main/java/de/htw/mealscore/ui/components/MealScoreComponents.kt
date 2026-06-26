package de.htw.mealscore.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import de.htw.mealscore.ui.navigation.MealScoreRoutes
import de.htw.mealscore.ui.theme.MealScoreBlue
import de.htw.mealscore.ui.theme.MealScoreGreen
import de.htw.mealscore.ui.theme.MealScoreNavy
import de.htw.mealscore.ui.theme.MealScoreSoftBlue
import de.htw.mealscore.ui.theme.MealScoreSoftGreen

@Composable
fun MealScoreLogo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.Bottom) {
        Text(
            text = "Meal",
            style = MaterialTheme.typography.displaySmall,
            color = MealScoreNavy,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Score",
            style = MaterialTheme.typography.displaySmall,
            color = MealScoreGreen,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Zurück")
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            color = MealScoreNavy,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (onSettings != null) {
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Einstellungen", tint = MealScoreNavy)
            }
        }
    }
}

@Composable
fun MealScoreCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        content = {
            Column(
                modifier = Modifier.padding(18.dp),
                content = content,
            )
        },
    )
}

@Composable
fun IconBubble(
    icon: ImageVector,
    tint: Color = MealScoreBlue,
    background: Color = MealScoreSoftBlue,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(64.dp)
            .background(background, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(34.dp))
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text) },
    )
}

@Composable
fun PrimaryActionCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MealScoreSoftBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.Add, contentDescription = null, tint = MealScoreBlue)
            Spacer(Modifier.size(10.dp))
            Text(text, color = MealScoreBlue, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MealScoreBottomBar(
    currentRoute: String,
    onHome: () -> Unit,
    onFoods: () -> Unit,
    onMeals: () -> Unit,
    onSync: () -> Unit,
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = currentRoute == MealScoreRoutes.HOME,
            onClick = onHome,
            icon = { Icon(Icons.Default.Home, contentDescription = null) },
            label = { Text("Home") },
        )
        NavigationBarItem(
            selected = currentRoute == MealScoreRoutes.FOODS,
            onClick = onFoods,
            icon = { Icon(Icons.Default.Search, contentDescription = null) },
            label = { Text("Lebensmittel") },
        )
        NavigationBarItem(
            selected = currentRoute == MealScoreRoutes.MEALS || currentRoute == MealScoreRoutes.MEAL_CREATE,
            onClick = onMeals,
            icon = { Icon(Icons.Default.Restaurant, contentDescription = null) },
            label = { Text("Gerichte") },
        )
        NavigationBarItem(
            selected = currentRoute == MealScoreRoutes.SYNC,
            onClick = onSync,
            icon = { Icon(Icons.Default.Sync, contentDescription = null) },
            label = { Text("Sync") },
        )
    }
}

@Composable
fun ScoreCircle(score: Double, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(70.dp)
            .background(MealScoreSoftGreen, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = score.toInt().toString(),
            color = MealScoreGreen,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = MealScoreNavy,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 18.dp, bottom = 10.dp),
    )
}

@Composable
fun SmallMeta(text: String) {
    Text(text = text, color = Color(0xFF5C6880), style = MaterialTheme.typography.bodyMedium)
}
