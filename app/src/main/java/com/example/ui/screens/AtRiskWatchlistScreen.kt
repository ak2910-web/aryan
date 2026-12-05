package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.InterventionEntity
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEngine
import com.example.ml.RiskLevel
import com.example.ui.MainViewModel
import com.example.ui.components.GradePill
import com.example.ui.components.RiskBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AtRiskWatchlistScreen(
    viewModel: MainViewModel,
    onStudentClick: (StudentEntity) -> Unit,
    onLogIntervention: (StudentEntity, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allInterventions by viewModel.allInterventions.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: At-Risk Watchlist, 1: Active Interventions Log
    var interventionStatusFilter by remember { mutableStateOf("All") }

    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    // Filter at-risk and moderate risk students
    val watchlistStudents = remember(allStudents) {
        allStudents.map { s ->
            Pair(s, AcademicMlEngine.predict(s))
        }.filter { it.second.riskLevel == RiskLevel.AT_RISK || it.second.riskLevel == RiskLevel.AVERAGE }
         .sortedBy { it.second.predictedScore }
    }

    val criticalAtRisk = remember(watchlistStudents) {
        watchlistStudents.filter { it.second.riskLevel == RiskLevel.AT_RISK }
    }

    val moderateRisk = remember(watchlistStudents) {
        watchlistStudents.filter { it.second.riskLevel == RiskLevel.AVERAGE }
    }

    val filteredInterventions = remember(allInterventions, interventionStatusFilter) {
        if (interventionStatusFilter == "All") allInterventions
        else allInterventions.filter { it.status == interventionStatusFilter }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("at_risk_watchlist_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .padding(horizontal = 16.dp)
        ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Watchlist Header Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = CrimsonDanger.copy(alpha = 0.12f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CrimsonDanger.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CrisisAlert,
                        contentDescription = null,
                        tint = CrimsonDanger,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Early Warning Academic Watchlist",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CrimsonDanger
                    )
                    Text(
                        text = "${criticalAtRisk.size} Critical Risk • ${moderateRisk.size} Moderate Monitoring",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Navigation Tabs (Watchlist vs Interventions Log)
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("At-Risk Queue (${watchlistStudents.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Action Logs (${allInterventions.size})") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == 0) {
            // Watchlist Student Queue
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 60.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(watchlistStudents, key = { it.first.id }) { (student, prediction) ->
                    WatchlistCard(
                        student = student,
                        prediction = prediction,
                        onClick = { onStudentClick(student) },
                        onAssignAction = {
                            val primaryAction = prediction.recommendations.firstOrNull()?.title ?: "Attendance Mentoring"
                            onLogIntervention(student, primaryAction)
                        }
                    )
                }
            }
        } else {
            // Interventions History Tab
            Column(modifier = Modifier.fillMaxSize()) {
                val statusFilters = listOf("All", "Planned", "In Progress", "Completed", "Under Review")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    statusFilters.forEach { st ->
                        FilterChip(
                            selected = interventionStatusFilter == st,
                            onClick = { interventionStatusFilter = st },
                            label = { Text(st, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (filteredInterventions.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No intervention logs for '$interventionStatusFilter'.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 60.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredInterventions, key = { it.id }) { intervention ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(1.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = intervention.studentName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(${intervention.studentId})",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = intervention.actionType,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            StatusBadge(intervention.status)
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "${dateFormat.format(Date(intervention.date))} • ${intervention.assignedStaff}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        if (intervention.notes.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = intervention.notes,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteIntervention(intervention) }
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
private fun WatchlistCard(
    student: StudentEntity,
    prediction: com.example.ml.PredictionResult,
    onClick: () -> Unit,
    onAssignAction: () -> Unit
) {
    val topNegativeFactor = prediction.shapFactors.firstOrNull { !it.isPositive }
    val primaryRec = prediction.recommendations.firstOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("watchlist_card_${student.studentId}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = student.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${student.studentId} • ${student.gradeLevel}-${student.section}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    GradePill(grade = prediction.letterGrade, score = prediction.predictedScore)
                    Spacer(modifier = Modifier.width(6.dp))
                    RiskBadge(riskLevel = prediction.riskLevel, compact = true)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Root Cause Tag
            if (topNegativeFactor != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CrimsonDanger.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            tint = CrimsonDanger,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Key Root Factor: ${topNegativeFactor.featureName} (${topNegativeFactor.rawValueString}, ${topNegativeFactor.impactPoints} pts)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CrimsonDanger
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Attendance: ${student.attendancePct}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (student.attendancePct < 75) CrimsonDanger else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Study: ${student.studyHoursPerWeek} h/wk",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Midterm: ${student.midtermScore}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Recommended Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = primaryRec?.title ?: "Plan Review",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onAssignAction,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.height(32.dp).testTag("assign_action_btn_${student.studentId}")
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Assign Action", fontSize = 11.sp)
                }
            }
        }
    }
}
