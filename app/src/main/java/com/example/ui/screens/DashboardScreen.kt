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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudentEntity
import com.example.ui.MainViewModel
import com.example.ui.UserRole
import com.example.ui.components.AttendanceCorrelationScatter
import com.example.ui.components.ClassComparisonChart
import com.example.ui.components.MetricCard
import com.example.ui.components.ScoreDistributionHistogram
import com.example.ui.components.SubjectPerformanceBreakdown
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.TealGreen

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToWatchlist: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onStudentClick: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val metrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val students by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()

    val classList = listOf("All Classes", "Grade 10-A", "Grade 10-B", "Grade 11-A", "Grade 11-B", "Grade 12-A", "Grade 12-B")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Banner Header with Role context
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_hero_banner"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = currentRole.label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row {
                                IconButton(
                                    onClick = { viewModel.showRoleSelectorDialog.value = true },
                                    modifier = Modifier.size(32.dp).testTag("switch_role_icon_btn")
                                ) {
                                    Icon(
                                        Icons.Default.School,
                                        contentDescription = "Switch Role",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (currentRole == UserRole.ADMIN) "Institutional Academic Intelligence" else "Class Performance & Risk Forecast",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "ML Ensemble Predictive Analytics • ${allStudents.size} enrolled students",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Class Cohort Filter Chips
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Cohort / Class",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${students.size} Students Filtered",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("class_filter_row")
                ) {
                    items(classList) { cls ->
                        FilterChip(
                            selected = selectedClass == cls,
                            onClick = { viewModel.setSelectedClass(cls) },
                            label = { Text(cls, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        // At-Risk Alert Banner (if at-risk students exist)
        if (metrics.atRiskCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("at_risk_alert_banner")
                        .clickable { onNavigateToWatchlist() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CrimsonDanger.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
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
                                text = "${metrics.atRiskCount} Students Flagged At-Risk (${metrics.atRiskPercentage.toInt()}%)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CrimsonDanger
                            )
                            Text(
                                text = "Attendance & midterm deficits detected. Tap to open Priority Action Queue.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = onNavigateToWatchlist,
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonDanger),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Watchlist", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // KPI Summary Metric Cards (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Cohort Average",
                        value = "${metrics.averageScore.toInt()}%",
                        subtitle = "ML Final Projection",
                        icon = Icons.Default.Analytics,
                        iconColor = MaterialTheme.colorScheme.primary,
                        badgeText = "Grade ${when {
                            metrics.averageScore >= 88 -> "A"
                            metrics.averageScore >= 75 -> "B"
                            metrics.averageScore >= 65 -> "C"
                            else -> "D"
                        }}",
                        badgeColor = EmeraldGreen,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_average_score"
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    MetricCard(
                        title = "At-Risk Count",
                        value = "${metrics.atRiskCount}",
                        subtitle = "${metrics.atRiskPercentage.toInt()}% of cohort",
                        icon = Icons.Default.Warning,
                        iconColor = CrimsonDanger,
                        badgeText = if (metrics.atRiskCount > 0) "Urgent" else "Clear",
                        badgeColor = if (metrics.atRiskCount > 0) CrimsonDanger else EmeraldGreen,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_at_risk_count"
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    MetricCard(
                        title = "Avg Attendance",
                        value = "${metrics.averageAttendance.toInt()}%",
                        subtitle = if (metrics.averageAttendance >= 80) "Healthy cohort rate" else "Needs boost",
                        icon = Icons.Default.CalendarToday,
                        iconColor = TealGreen,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_attendance"
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    MetricCard(
                        title = "High Achievers",
                        value = "${metrics.highAchieversCount}",
                        subtitle = "Predicted Grade A (90%+)",
                        icon = Icons.Default.CheckCircle,
                        iconColor = EmeraldGreen,
                        modifier = Modifier.weight(1f),
                        testTag = "kpi_high_achievers"
                    )
                }
            }
        }

        // Grade Distribution Histogram
        item {
            ScoreDistributionHistogram(students = students)
        }

        // Attendance Correlation Scatter Plot
        item {
            AttendanceCorrelationScatter(
                students = students,
                onStudentSelected = { onStudentClick(it) }
            )
        }

        // Class-by-Class Comparative Bar Chart
        item {
            ClassComparisonChart(
                students = allStudents,
                onClassSelected = { clsName ->
                    viewModel.setSelectedClass(clsName)
                }
            )
        }

        // Subject Performance Breakdown
        item {
            SubjectPerformanceBreakdown(students = students)
        }

        // Bottom Actions Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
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
                        Text(
                            text = "Manage Student Records",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Add custom students or export CSV dataset",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        OutlinedButton(
                            onClick = { viewModel.showCsvDialog.value = true },
                            modifier = Modifier.testTag("manage_csv_btn")
                        ) {
                            Text("CSV Data", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
