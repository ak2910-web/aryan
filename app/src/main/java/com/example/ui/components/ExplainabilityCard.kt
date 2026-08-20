package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ml.ShapFactor
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.TealGreen
import kotlin.math.abs

enum class ExplainabilityFilter(val label: String) {
    ALL("All Factors"),
    RISK("Risk Factors (-)"),
    POSITIVE("Strengths (+)"),
    WEIGHTS("Global Weights")
}

data class GlobalFeatureWeight(
    val name: String,
    val percentage: Int,
    val category: String,
    val color: Color
)

/**
 * Dedicated, comprehensive Explainability component for ML Student Performance Predictions.
 * Displays SHAP-style point attribution, primary factor breakdown (Attendance, Study Hours,
 * Exam Mastery, Coursework Consistency), and feature importance distribution.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PredictionExplainabilityCard(
    shapFactors: List<ShapFactor>,
    baselineScore: Double,
    finalScore: Double,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(ExplainabilityFilter.ALL) }

    // Summary calculations
    val positiveFactors = remember(shapFactors) { shapFactors.filter { it.isPositive } }
    val negativeFactors = remember(shapFactors) { shapFactors.filter { !it.isPositive } }
    val totalPositivePoints = remember(positiveFactors) { positiveFactors.sumOf { it.impactPoints } }
    val totalNegativePoints = remember(negativeFactors) { negativeFactors.sumOf { it.impactPoints } }

    val displayedFactors = remember(selectedFilter, shapFactors) {
        when (selectedFilter) {
            ExplainabilityFilter.ALL -> shapFactors
            ExplainabilityFilter.RISK -> shapFactors.filter { !it.isPositive }
            ExplainabilityFilter.POSITIVE -> shapFactors.filter { it.isPositive }
            ExplainabilityFilter.WEIGHTS -> emptyList()
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val globalFeatureWeights = remember(primaryColor) {
        listOf(
            GlobalFeatureWeight("Midterm Exam & Prior GPA", 32, "Exam Foundations", primaryColor),
            GlobalFeatureWeight("Class Attendance Compliance", 24, "Attendance", EmeraldGreen),
            GlobalFeatureWeight("Continuous Coursework & Quizzes", 18, "Coursework", TealGreen),
            GlobalFeatureWeight("Weekly Dedicated Study Hours", 14, "Study Engagement", AmberWarning),
            GlobalFeatureWeight("Subject Baseline Foundations", 8, "Academics", Color(0xFF8B5CF6)),
            GlobalFeatureWeight("Digital Access & Socio-Context", 4, "Environment", Color(0xFF64748B))
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prediction_explainability_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Title and Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "ML Explainability",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "Prediction Explainability & Factors",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Primary drivers influencing the predicted grade",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Score Attribution Waterfall Banner
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Class Baseline", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${baselineScore.toInt()}%",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Strengths", fontSize = 10.sp, color = EmeraldGreen, fontWeight = FontWeight.SemiBold)
                        Text(
                            "+${String.format("%.1f", totalPositivePoints)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                    }

                    Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Risk Penalties", fontSize = 10.sp, color = CrimsonDanger, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${String.format("%.1f", totalNegativePoints)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CrimsonDanger
                        )
                    }

                    Text("=", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Prediction", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text(
                            "${finalScore.toInt()}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips Row
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExplainabilityFilter.values().forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                fontSize = 11.sp,
                                fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("explainability_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedFilter == ExplainabilityFilter.WEIGHTS) {
                // Global Model Architecture Weights View
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Global Feature Importance Hierarchy",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "How the predictive ML model weights each domain across the student population:",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    globalFeatureWeights.forEach { weight ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = weight.name,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${weight.percentage}% Weight",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = weight.color
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(weight.percentage / 100f)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(weight.color)
                                )
                            }
                        }
                    }
                }
            } else {
                // Feature by Feature Attribution List
                if (displayedFactors.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No factors match the selected filter criteria.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    displayedFactors.forEach { factor ->
                        FactorAttributionRow(factor = factor)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pedagogical Key Takeaway Banner
            val topDrag = negativeFactors.minByOrNull { it.impactPoints }
            val topBoost = positiveFactors.maxByOrNull { it.impactPoints }

            if (topDrag != null || topBoost != null) {
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (topDrag != null && abs(topDrag.impactPoints) > (topBoost?.impactPoints ?: 0.0))
                            CrimsonLight.copy(alpha = 0.5f)
                        else
                            EmeraldLight.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (topDrag != null && abs(topDrag.impactPoints) > (topBoost?.impactPoints ?: 0.0))
                                Icons.Default.Warning
                            else
                                Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = if (topDrag != null && abs(topDrag.impactPoints) > (topBoost?.impactPoints ?: 0.0))
                                CrimsonDanger
                            else
                                EmeraldGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (topDrag != null && abs(topDrag.impactPoints) > (topBoost?.impactPoints ?: 0.0))
                                "Primary Drag: ${topDrag.featureName} (${topDrag.rawValueString}) costs ${topDrag.impactPoints} pts. Prioritize this area for score recovery."
                            else if (topBoost != null)
                                "Key Strength: ${topBoost.featureName} (${topBoost.rawValueString}) contributes +${topBoost.impactPoints} pts to the overall forecast."
                            else
                                "Model is in balanced baseline standing.",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Individual factor attribution row with categorical icon, impact bar, and explanatory note.
 */
@Composable
private fun FactorAttributionRow(
    factor: ShapFactor,
    modifier: Modifier = Modifier
) {
    val isPositive = factor.isPositive
    val barColor = if (isPositive) EmeraldGreen else CrimsonDanger
    val maxScale = 14.0 // Reference max SHAP magnitude for visual scaling
    val barFraction = (abs(factor.impactPoints) / maxScale).coerceIn(0.08, 1.0).toFloat()

    val animatedFraction by animateFloatAsState(
        targetValue = barFraction,
        animationSpec = tween(600),
        label = "shap_bar_anim"
    )

    val categoryIcon = getCategoryIcon(factor.category)

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(barColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = factor.category,
                            tint = barColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = factor.featureName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = factor.rawValueString,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Point Impact Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(barColor.copy(alpha = 0.15f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isPositive) "+${factor.impactPoints} pts" else "${factor.impactPoints} pts",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = barColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Impact Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Contextual Plain-English Explanation
            Text(
                text = factor.explanation,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 15.sp
            )
        }
    }
}

private fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "attendance" -> Icons.Default.CalendarToday
        "study time", "study habits" -> Icons.Default.Timer
        "exam history", "exam", "midterm" -> Icons.Default.FactCheck
        "coursework", "assignments" -> Icons.Default.Assignment
        "academics", "subjects" -> Icons.Default.MenuBook
        "environment", "internet" -> Icons.Default.Wifi
        "family", "parental" -> Icons.Default.FamilyRestroom
        else -> Icons.Default.AutoGraph
    }
}
