package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.GoogleSignInButton
import com.example.model.DailyMealPlan
import com.example.model.MealAnalysis
import com.example.model.formatOneDecimal
import com.example.ui.PlateCheckUiState
import com.example.ui.theme.IbmPlexMonoFamily
import com.example.ui.theme.LocalPlateCheckColors
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HistoryScreen(
    currentUser: FirebaseUser?,
    uiState: PlateCheckUiState,
    onSignInSuccess: () -> Unit,
    onSignInError: (String) -> Unit,
    onSignOut: () -> Unit,
    onInspectMeal: (MealAnalysis) -> Unit,
    onRenameMeal: (String, String) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onDeleteMealPlan: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalPlateCheckColors.current
    val dateFormatter = remember { SimpleDateFormat("MMM d \u00b7 h:mm a", Locale.getDefault()) }
    var editingMeal by remember { mutableStateOf<MealAnalysis?>(null) }
    var editTitleText by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            item(key = "header") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Meal Log",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Saved meal scans, nutrition scores, and full-day plans synced to your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (currentUser == null) {
                item(key = "sign_in_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudSync,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Sync your nutrition log",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Sign in with Google to save analyzed plates, track calories and protein over time, and keep your weight goals and meal plans across devices.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            GoogleSignInButton(
                                onAuthSuccess = onSignInSuccess,
                                onAuthError = onSignInError
                            )
                        }
                    }
                }
            } else {
                item(key = "account_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.hairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentUser.displayName?.ifBlank { null } ?: "Signed in",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val email = currentUser.email
                                if (!email.isNullOrBlank()) {
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ext.hairlineBorder),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Sign out", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                // Saved summary metrics
                if (uiState.savedMeals.isNotEmpty()) {
                    val avgScore = uiState.savedMeals.map { it.score }.average()
                    val totalCals = uiState.savedMeals.take(4).sumOf { it.calories }
                    val totalProtein = uiState.savedMeals.take(4).sumOf { it.proteinGrams }.roundToInt()
                    item(key = "stats_card") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                SummaryMetric("Saved", "${uiState.savedMeals.size} meals")
                                SummaryMetric("Avg score", "${formatOneDecimal(avgScore)} / 10")
                                SummaryMetric("Recent", "$totalCals kcal")
                                SummaryMetric("Protein", "$totalProtein g")
                            }
                        }
                    }
                }

                val err = uiState.historyError
                if (!err.isNullOrBlank()) {
                    item(key = "history_error") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ext.negativeBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ext.negativeText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                item(key = "meals_eyebrow") {
                    Text(
                        text = "ANALYZED MEALS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.labelText,
                        letterSpacing = 1.4.sp
                    )
                }

                when {
                    uiState.historyLoading -> {
                        item(key = "loading") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(strokeWidth = 2.5.dp)
                            }
                        }
                    }

                    uiState.savedMeals.isEmpty() -> {
                        item(key = "empty_meals") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.hairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.RestaurantMenu,
                                        contentDescription = null,
                                        tint = ext.labelText,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "No saved meals yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Analyze a photo on the Check tab and tap Save to log to keep a record here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        items(items = uiState.savedMeals, key = { it.id }) { meal ->
                            SavedMealCard(
                                meal = meal,
                                formattedDate = meal.createdAtMs?.let { dateFormatter.format(Date(it)) } ?: "Just now",
                                onClick = { onInspectMeal(meal) },
                                onEdit = {
                                    editingMeal = meal
                                    editTitleText = meal.title
                                },
                                onDelete = { onDeleteMeal(meal.id) }
                            )
                        }
                    }
                }

                if (uiState.savedMealPlans.isNotEmpty()) {
                    item(key = "plans_eyebrow") {
                        Text(
                            text = "SAVED DAILY PLANS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.labelText,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(items = uiState.savedMealPlans, key = { it.id }) { plan ->
                        SavedMealPlanCard(
                            plan = plan,
                            formattedDate = plan.createdAtMs?.let { dateFormatter.format(Date(it)) } ?: "Saved",
                            onDelete = { onDeleteMealPlan(plan.id) }
                        )
                    }
                }
            }

            item(key = "spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    val targetMeal = editingMeal
    if (targetMeal != null) {
        AlertDialog(
            onDismissRequest = { editingMeal = null },
            title = { Text("Rename meal") },
            text = {
                OutlinedTextField(
                    value = editTitleText,
                    onValueChange = { editTitleText = it.take(160) },
                    singleLine = true,
                    label = { Text("Meal name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editTitleText.isNotBlank()) {
                            onRenameMeal(targetMeal.id, editTitleText)
                        }
                        editingMeal = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMeal = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = IbmPlexMonoFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SavedMealCard(
    meal: MealAnalysis,
    formattedDate: String,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalPlateCheckColors.current
    val scoreColor = when {
        meal.score >= 7.0 -> ext.scoreGreen
        meal.score >= 5.0 -> ext.barAmber
        else -> ext.barRed
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = meal.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = ext.positiveBg) {
                    Text(
                        text = "${formatOneDecimal(meal.score)} / 10",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scoreColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = ext.hairlineBorder)
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${meal.calories} kcal \u00b7 ${formatOneDecimal(meal.proteinGrams)} g protein \u00b7 ${meal.sodiumMg} mg Na",
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Rename meal",
                        tint = ext.labelText,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete meal",
                        tint = ext.negativeText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedMealPlanCard(
    plan: DailyMealPlan,
    formattedDate: String,
    onDelete: () -> Unit
) {
    val ext = LocalPlateCheckColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${plan.dietPreference.displayLabel} \u00b7 ${plan.dailyCalories} kcal",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$formattedDate \u00b7 ${plan.dailyProteinGrams} g protein target",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete meal plan",
                        tint = ext.negativeText,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            if (plan.meals.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                plan.meals.forEach { m ->
                    Text(
                        text = "\u2022 ${m.slot}: ${m.title} (${m.calories} kcal, ${m.proteinGrams} g)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }
        }
    }
}
