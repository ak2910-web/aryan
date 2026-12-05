package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ml.AcademicMlEngine
import com.example.ml.RiskLevel
import com.example.ui.MainViewModel
import com.example.ui.components.PredictionExplainabilityCard
import com.example.ui.components.RadialRiskGauge
import com.example.ui.components.RiskBadge
import com.example.ui.components.ShapWaterfallChart
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGreen

@Composable
fun WhatIfSimulatorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val loadedName by viewModel.simLoadedStudentName.collectAsStateWithLifecycle()
    val attendance by viewModel.simAttendance.collectAsStateWithLifecycle()
    val studyHours by viewModel.simStudyHours.collectAsStateWithLifecycle()
    val midterm by viewModel.simMidterm.collectAsStateWithLifecycle()
    val assignments by viewModel.simAssignments.collectAsStateWithLifecycle()
    val quizzes by viewModel.simQuizzes.collectAsStateWithLifecycle()
    val math by viewModel.simMath.collectAsStateWithLifecycle()
    val science by viewModel.simScience.collectAsStateWithLifecycle()
    val english by viewModel.simEnglish.collectAsStateWithLifecycle()
    val history by viewModel.simHistory.collectAsStateWithLifecycle()
    val gpa by viewModel.simGpa.collectAsStateWithLifecycle()
    val internet by viewModel.simInternet.collectAsStateWithLifecycle()
    val extracurricular by viewModel.simExtracurricular.collectAsStateWithLifecycle()
    val parentEdu by viewModel.simParentEdu.collectAsStateWithLifecycle()

    // Calculate prediction dynamically
    val prediction = remember(
        attendance, studyHours, midterm, assignments, quizzes,
        math, science, english, history, gpa, internet, extracurricular, parentEdu
    ) {
        AcademicMlEngine.predictCustom(
            attendancePct = attendance,
            studyHoursPerWeek = studyHours,
            midtermScore = midterm,
            assignmentScore = assignments,
            quizScore = quizzes,
            mathScore = math,
            scienceScore = science,
            englishScore = english,
            historyScore = history,
            extracurricularLevel = extracurricular,
            parentalEducation = parentEdu,
            socioEconomicStatus = "Middle",
            internetAccess = internet,
            previousTermGpa = gpa
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("what_if_simulator_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Header & Reset
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "What-If Academic Simulator",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = if (loadedName != null) "Simulating trajectory for: $loadedName" else "Interactive ML sensitivity laboratory",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    IconButton(
                        onClick = { viewModel.resetSimulatorToDefaults() },
                        modifier = Modifier.testTag("reset_simulator_btn")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset Defaults")
                    }
                }
            }
        }

        // Live Prediction Projection Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth().testTag("simulator_projection_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Simulated Final Score",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${prediction.predictedScore.toInt()}%",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Grade ${prediction.letterGrade}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        RiskBadge(riskLevel = prediction.riskLevel)
                    }

                    RadialRiskGauge(
                        score = prediction.predictedScore,
                        confidencePct = prediction.confidencePct,
                        riskLevel = prediction.riskLevel,
                        modifier = Modifier.size(110.dp)
                    )
                }
            }
        }

        // Interactive Sliders Section
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Adjust Academic Drivers",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Drag sliders to test how changes in attendance, study hours, or coursework impact outcomes",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Attendance Slider
                    SliderField(
                        label = "Class Attendance Rate",
                        valueText = "${attendance.toInt()}%",
                        value = attendance.toFloat(),
                        range = 30f..100f,
                        onValueChange = { viewModel.simAttendance.value = it.toDouble() },
                        testTag = "slider_attendance"
                    )

                    // Study Hours Slider
                    SliderField(
                        label = "Weekly Focused Study Hours",
                        valueText = "${studyHours.toInt()} hrs/wk",
                        value = studyHours.toFloat(),
                        range = 0f..25f,
                        onValueChange = { viewModel.simStudyHours.value = it.toDouble() },
                        testTag = "slider_study_hours"
                    )

                    // Midterm Score Slider
                    SliderField(
                        label = "Midterm Exam Score",
                        valueText = "${midterm.toInt()}%",
                        value = midterm.toFloat(),
                        range = 20f..100f,
                        onValueChange = { viewModel.simMidterm.value = it.toDouble() },
                        testTag = "slider_midterm"
                    )

                    // Coursework / Assignments Slider
                    SliderField(
                        label = "Continuous Assignments & Homework",
                        valueText = "${assignments.toInt()}%",
                        value = assignments.toFloat(),
                        range = 20f..100f,
                        onValueChange = { viewModel.simAssignments.value = it.toDouble() },
                        testTag = "slider_assignments"
                    )

                    // Mathematics
                    SliderField(
                        label = "Mathematics Performance",
                        valueText = "${math.toInt()}%",
                        value = math.toFloat(),
                        range = 20f..100f,
                        onValueChange = { viewModel.simMath.value = it.toDouble() }
                    )

                    // Science
                    SliderField(
                        label = "Science Performance",
                        valueText = "${science.toInt()}%",
                        value = science.toFloat(),
                        range = 20f..100f,
                        onValueChange = { viewModel.simScience.value = it.toDouble() }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Digital / Home Internet Access", fontSize = 13.sp)
                        Switch(
                            checked = internet,
                            onCheckedChange = { viewModel.simInternet.value = it }
                        )
                    }
                }
            }
        }

        // Live Dynamic Prediction Explainability & Feature Drivers
        item {
            PredictionExplainabilityCard(
                shapFactors = prediction.shapFactors,
                baselineScore = prediction.baselineScore,
                finalScore = prediction.predictedScore
            )
        }

        // Educational ML System Architecture Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How EduPredict ML Architecture Works",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "1. Ensemble Model Weights: 35% Midterm/Exam mastery, 25% Attendance compliance, 15% Continuous assignments, 12% Log-scaled study hours, 8% Prior GPA, and 5% Resource context.\n" +
                               "2. Non-Linear Penalties: Attendance below 75% triggers steep non-linear drop-offs representing classroom disconnect.\n" +
                               "3. SHAP Explainability: Every prediction calculates exact marginal point contributions relative to population baseline (72.0%), making AI decisions transparent and actionable.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
}

@Composable
private fun SliderField(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String = "slider"
) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(
                text = valueText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.fillMaxWidth().testTag(testTag)
        )
    }
}
