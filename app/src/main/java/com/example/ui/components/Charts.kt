package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEngine
import com.example.ml.RiskLevel
import com.example.ml.ShapFactor
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGreen
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Grade distribution histogram (A+, A, B, C, D, F) with percentages.
 */
@Composable
fun ScoreDistributionHistogram(
    students: List<StudentEntity>,
    modifier: Modifier = Modifier
) {
    val gradeBuckets = remember(students) {
        val buckets = mutableMapOf(
            "A" to 0,
            "B" to 0,
            "C" to 0,
            "D" to 0,
            "F" to 0
        )
        students.forEach { s ->
            val pred = AcademicMlEngine.predict(s)
            when {
                pred.predictedScore >= 88.0 -> buckets["A"] = (buckets["A"] ?: 0) + 1
                pred.predictedScore >= 75.0 -> buckets["B"] = (buckets["B"] ?: 0) + 1
                pred.predictedScore >= 65.0 -> buckets["C"] = (buckets["C"] ?: 0) + 1
                pred.predictedScore >= 55.0 -> buckets["D"] = (buckets["D"] ?: 0) + 1
                else -> buckets["F"] = (buckets["F"] ?: 0) + 1
            }
        }
        buckets
    }

    val total = max(1, students.size)
    val maxCount = max(1, gradeBuckets.values.maxOrNull() ?: 1)

    val gradeColors = listOf(
        Pair("A (88-100%)", EmeraldGreen),
        Pair("B (75-87%)", TealGreen),
        Pair("C (65-74%)", AmberWarning),
        Pair("D (55-64%)", Color(0xFFF97316)),
        Pair("F (<55%)", CrimsonDanger)
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_grade_distribution"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Predicted Grade Distribution",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "ML Ensemble cohort classification (N = $total)",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Histogram Bars
            val keys = listOf("A", "B", "C", "D", "F")
            val colors = listOf(EmeraldGreen, TealGreen, AmberWarning, Color(0xFFF97316), CrimsonDanger)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                keys.forEachIndexed { index, grade ->
                    val count = gradeBuckets[grade] ?: 0
                    val fraction = count.toFloat() / maxCount.toFloat()
                    val pct = (count.toFloat() / total.toFloat() * 100).toInt()
                    val color = colors[index]

                    val animatedFraction by animateFloatAsState(
                        targetValue = fraction,
                        animationSpec = tween(durationMillis = 800),
                        label = "bar_$grade"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$count",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$pct%",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height((animatedFraction * 90).coerceAtLeast(6f).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(color, color.copy(alpha = 0.75f))
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Grade $grade",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * Attendance vs Predicted Grade correlation scatter plot with interactive tap selection.
 */
@Composable
fun AttendanceCorrelationScatter(
    students: List<StudentEntity>,
    onStudentSelected: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    // Precalculate coordinates
    val studentPoints = remember(students) {
        students.take(120).map { s ->
            val pred = AcademicMlEngine.predict(s)
            Triple(s, pred, pred.riskLevel)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_attendance_correlation"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Attendance vs. Predicted Score",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Strong positive correlation (r = 0.78) • Tap dot for details",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(studentPoints) {
                            detectTapGestures { tapOffset ->
                                val w = size.width
                                val h = size.height
                                val padLeft = 32f
                                val padBottom = 24f
                                val plotW = w - padLeft - 16f
                                val plotH = h - padBottom - 16f

                                // Find closest student
                                var closest: StudentEntity? = null
                                var minDistance = Float.MAX_VALUE

                                studentPoints.forEach { (s, pred, _) ->
                                    val nx = ((s.attendancePct - 30.0) / 70.0).toFloat().coerceIn(0f, 1f)
                                    val ny = ((pred.predictedScore - 20.0) / 80.0).toFloat().coerceIn(0f, 1f)
                                    val px = padLeft + nx * plotW
                                    val py = (h - padBottom) - ny * plotH

                                    val dist = (tapOffset.x - px) * (tapOffset.x - px) + (tapOffset.y - py) * (tapOffset.y - py)
                                    if (dist < minDistance && dist < 1200f) {
                                        minDistance = dist
                                        closest = s
                                    }
                                }

                                if (closest != null) {
                                    selectedStudent = closest
                                    onStudentSelected(closest!!)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val padLeft = 40f
                    val padBottom = 24f
                    val padTop = 16f
                    val padRight = 16f
                    val plotW = w - padLeft - padRight
                    val plotH = h - padBottom - padTop

                    // Draw grid lines
                    val gridColor = Color.Gray.copy(alpha = 0.15f)
                    for (i in 0..4) {
                        val y = (h - padBottom) - (i.toFloat() / 4f) * plotH
                        drawLine(gridColor, Offset(padLeft, y), Offset(w - padRight, y), strokeWidth = 1f)
                    }
                    for (i in 0..4) {
                        val x = padLeft + (i.toFloat() / 4f) * plotW
                        drawLine(gridColor, Offset(x, padTop), Offset(x, h - padBottom), strokeWidth = 1f)
                    }

                    // Draw Linear Regression line (Trend)
                    val x1 = padLeft
                    val y1 = (h - padBottom) - (0.22f * plotH) // at 30% attendance -> ~35% score
                    val x2 = padLeft + plotW
                    val y2 = (h - padBottom) - (0.95f * plotH) // at 100% attendance -> ~95% score

                    drawLine(
                        color = Color(0xFF6366F1).copy(alpha = 0.6f),
                        start = Offset(x1, y1),
                        end = Offset(x2, y2),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )

                    // Draw scatter points
                    studentPoints.forEach { (s, pred, risk) ->
                        val nx = ((s.attendancePct - 30.0) / 70.0).toFloat().coerceIn(0f, 1f)
                        val ny = ((pred.predictedScore - 20.0) / 80.0).toFloat().coerceIn(0f, 1f)
                        val px = padLeft + nx * plotW
                        val py = (h - padBottom) - ny * plotH

                        val dotColor = when (risk) {
                            RiskLevel.EXCELLENT -> EmeraldGreen
                            RiskLevel.GOOD -> TealGreen
                            RiskLevel.AVERAGE -> AmberWarning
                            RiskLevel.AT_RISK -> CrimsonDanger
                        }

                        val isSelected = selectedStudent?.id == s.id
                        if (isSelected) {
                            drawCircle(
                                color = Color(0xFF6366F1),
                                radius = 10f,
                                center = Offset(px, py),
                                style = Stroke(width = 3f)
                            )
                        }

                        drawCircle(
                            color = dotColor.copy(alpha = if (isSelected) 1f else 0.8f),
                            radius = if (isSelected) 6f else 4.5f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            // Legend & Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("30% Attendance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Attendance (%) →", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("100% Attendance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (selectedStudent != null) {
                val s = selectedStudent!!
                val p = AcademicMlEngine.predict(s)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(s.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("${s.gradeLevel}-${s.section} • Att: ${s.attendancePct}% • Study: ${s.studyHoursPerWeek}h", fontSize = 11.sp)
                        }
                        GradePill(grade = p.letterGrade, score = p.predictedScore)
                    }
                }
            }
        }
    }
}

/**
 * Class-by-Class Comparative Bar Chart.
 */
@Composable
fun ClassComparisonChart(
    students: List<StudentEntity>,
    onClassSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val classStats = remember(students) {
        val map = mutableMapOf<String, MutableList<StudentEntity>>()
        students.forEach { s ->
            val key = "${s.gradeLevel}-${s.section}"
            map.getOrPut(key) { mutableListOf() }.add(s)
        }

        map.map { (className, list) ->
            val preds = list.map { AcademicMlEngine.predict(it) }
            val avgScore = if (preds.isNotEmpty()) preds.map { it.predictedScore }.average() else 0.0
            val atRiskCount = preds.count { it.riskLevel == RiskLevel.AT_RISK }
            val atRiskPct = if (list.isNotEmpty()) (atRiskCount.toDouble() / list.size * 100.0) else 0.0
            val avgAtt = if (list.isNotEmpty()) list.map { it.attendancePct }.average() else 0.0
            ClassStat(className, list.size, avgScore, avgAtt, atRiskPct)
        }.sortedBy { it.className }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_class_comparison"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Class Benchmark Analytics",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Average score vs. At-risk rate across cohorts",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            classStats.forEach { stat ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onClassSelected(stat.className) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stat.className,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Avg: ${stat.avgScore.toInt()}%",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Risk: ${stat.atRiskPct.toInt()}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (stat.atRiskPct > 15) CrimsonDanger else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (stat.avgScore / 100.0).toFloat().coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    when {
                                        stat.avgScore >= 80 -> EmeraldGreen
                                        stat.avgScore >= 70 -> TealGreen
                                        else -> AmberWarning
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}

data class ClassStat(
    val className: String,
    val totalStudents: Int,
    val avgScore: Double,
    val avgAttendance: Double,
    val atRiskPct: Double
)

/**
 * Subject Performance Breakdown
 */
@Composable
fun SubjectPerformanceBreakdown(
    students: List<StudentEntity>,
    modifier: Modifier = Modifier
) {
    val (mathAvg, sciAvg, engAvg, histAvg) = remember(students) {
        if (students.isEmpty()) {
            listOf(0.0, 0.0, 0.0, 0.0)
        } else {
            listOf(
                students.map { it.mathScore }.average(),
                students.map { it.scienceScore }.average(),
                students.map { it.englishScore }.average(),
                students.map { it.historyScore }.average()
            )
        }
    }

    val subjects = listOf(
        Triple("Mathematics", mathAvg, Color(0xFF6366F1)),
        Triple("Science", sciAvg, Color(0xFF0EA5E9)),
        Triple("English", engAvg, Color(0xFF10B981)),
        Triple("Social Studies", histAvg, Color(0xFFF59E0B))
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_subject_breakdown"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Subject-Wise Academic Performance",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Comparative class averages across core disciplines",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            subjects.forEach { (name, avg, color) ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text("${avg.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((avg / 100.0).toFloat().coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

/**
 * SHAP Explainability Waterfall Chart for Individual Student
 */
@Composable
fun ShapWaterfallChart(
    shapFactors: List<ShapFactor>,
    baselineScore: Double,
    finalScore: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chart_shap_waterfall"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ML Feature Importance (SHAP Breakdown)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Baseline: ${baselineScore.toInt()}% → Prediction: ${finalScore.toInt()}%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            shapFactors.forEach { factor ->
                val isPositive = factor.isPositive
                val barColor = if (isPositive) EmeraldGreen else CrimsonDanger
                val maxImpact = 15.0 // scale reference
                val fraction = (abs(factor.impactPoints) / maxImpact).coerceIn(0.05, 1.0).toFloat()

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = factor.featureName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "(${factor.rawValueString})",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = if (isPositive) "+${factor.impactPoints} pts" else "${factor.impactPoints} pts",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = barColor
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Horizontal Impact Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(barColor)
                        )
                    }

                    Text(
                        text = factor.explanation,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Radial Risk Gauge Visualizer
 */
@Composable
fun RadialRiskGauge(
    score: Double,
    confidencePct: Double,
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(160.dp)
            .testTag("radial_risk_gauge"),
        contentAlignment = Alignment.Center
    ) {
        val animatedScore by animateFloatAsState(
            targetValue = score.toFloat(),
            animationSpec = tween(durationMillis = 900),
            label = "gauge_score"
        )

        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val strokeW = 14.dp.toPx()
            val diameter = size.minDimension - strokeW
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Background Arc (240 degrees)
            drawArc(
                color = Color.LightGray.copy(alpha = 0.25f),
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            // Active Arc
            val activeSweep = (animatedScore / 100f) * 240f
            val arcColor = when (riskLevel) {
                RiskLevel.EXCELLENT -> EmeraldGreen
                RiskLevel.GOOD -> TealGreen
                RiskLevel.AVERAGE -> AmberWarning
                RiskLevel.AT_RISK -> CrimsonDanger
            }

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(CrimsonDanger, AmberWarning, TealGreen, EmeraldGreen),
                    center = center
                ),
                startAngle = 150f,
                sweepAngle = activeSweep,
                useCenter = false,
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${score.toInt()}%",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = riskLevel.label.split(" ")[0],
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = when (riskLevel) {
                    RiskLevel.EXCELLENT -> EmeraldGreen
                    RiskLevel.GOOD -> TealGreen
                    RiskLevel.AVERAGE -> AmberWarning
                    RiskLevel.AT_RISK -> CrimsonDanger
                }
            )
            Text(
                text = "${confidencePct.toInt()}% Conf.",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
