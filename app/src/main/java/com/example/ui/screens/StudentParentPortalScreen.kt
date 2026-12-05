package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.InterventionEntity
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEngine
import com.example.ml.AcademicMlEnsemble
import com.example.ml.RiskLevel
import com.example.ui.MainViewModel
import com.example.ui.components.AnimatedProgressBar
import com.example.ui.components.AnimatedScoreText
import com.example.ui.components.BehavioralClusterCard
import com.example.ui.components.CollaborativeRecommenderCard
import com.example.ui.components.GlassCard
import com.example.ui.components.PredictionExplainabilityCard
import com.example.ui.components.PulsingRiskDot
import com.example.ui.components.RadialRiskGauge
import com.example.ui.components.RiskBadge
import com.example.ui.components.ShapWaterfallChart
import com.example.ui.components.StatusBadge
import com.example.ui.components.TrajectoryForecastCard
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.TealGreen
import com.example.ui.theme.TealLight
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudentParentPortalScreen(
    viewModel: MainViewModel,
    onOpenFullSimulator: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    val allInterventions by viewModel.allInterventions.collectAsStateWithLifecycle()
    val loggedInStudent by viewModel.loggedInStudent.collectAsStateWithLifecycle()
    val loginError by viewModel.loginErrorMessage.collectAsStateWithLifecycle()

    var inputStudentId by remember { mutableStateOf("") }

    if (loggedInStudent == null) {
        // Render Student / Parent Login Form
        StudentParentLoginView(
            allStudents = allStudents,
            inputStudentId = inputStudentId,
            onInputChange = { inputStudentId = it },
            errorMessage = loginError,
            onLogin = { id -> viewModel.loginStudent(id) },
            modifier = modifier
        )
    } else {
        // Render Read-Only Authenticated Student Portal
        val student = loggedInStudent!!
        val studentInterventions = remember(student, allInterventions) {
            allInterventions.filter { it.studentId == student.studentId }
        }

        StudentParentDashboardView(
            student = student,
            interventions = studentInterventions,
            onLogout = { viewModel.logoutStudent() },
            onOpenFullSimulator = { onOpenFullSimulator(student) },
            modifier = modifier
        )
    }
}

/**
 * Dedicated Student & Parent Login Screen
 */
@Composable
private fun StudentParentLoginView(
    allStudents: List<StudentEntity>,
    inputStudentId: String,
    onInputChange: (String) -> Unit,
    errorMessage: String?,
    onLogin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_parent_login_view"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        item {
            Spacer(modifier = Modifier.height(10.dp))

            // Security & Portal Brand Hero Card with Glassmorphic Gradient
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Student & Family Portal",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Confidential, read-only academic forecast, current grades, attendance metrics, and personalized AI improvement suggestions.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // Login Input Glass Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                testTag = "student_login_card"
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Student Sign-In",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = inputStudentId,
                        onValueChange = onInputChange,
                        label = { Text("Enter Unique Student ID *") },
                        placeholder = { Text("e.g. STU-2024001") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        isError = errorMessage != null,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("student_login_input")
                    )

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingRiskDot(color = CrimsonDanger, size = 6.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = errorMessage,
                                color = CrimsonDanger,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { onLogin(inputStudentId) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("student_login_submit_btn")
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign In with Student ID", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Read-only indicator tag
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Authentication requires your assigned unique Student ID",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Fast Demo Login Accounts for ease of testing
        if (allStudents.isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Quick Demo Accounts (Tap to Login):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        // Select 3 diverse student examples: high performer, average, at-risk
                        val sampleHigh = allStudents.firstOrNull { it.midtermScore >= 88 } ?: allStudents[0]
                        val sampleAvg = allStudents.firstOrNull { it.midtermScore in 70.0..82.0 } ?: allStudents.getOrNull(1) ?: sampleHigh
                        val sampleRisk = allStudents.firstOrNull { it.attendancePct < 70 || it.midtermScore < 60 } ?: allStudents.last()

                        val demoList = listOf(
                            Triple(sampleHigh, "High Performer", EmeraldGreen),
                            Triple(sampleAvg, "Average Student", AmberWarning),
                            Triple(sampleRisk, "At-Risk Support", CrimsonDanger)
                        )

                        demoList.forEach { (student, tag, tagColor) ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, tagColor.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { onLogin(student.studentId) }
                                    .testTag("demo_login_${student.studentId}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = student.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(${student.studentId})",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${student.gradeLevel}-${student.section} • Midterm ${student.midtermScore.toInt()}% • Attendance ${student.attendancePct.toInt()}%",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(tagColor.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = tagColor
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

/**
 * Authenticated Read-Only Student & Parent Dashboard View
 */
@Composable
private fun StudentParentDashboardView(
    student: StudentEntity,
    interventions: List<InterventionEntity>,
    onLogout: () -> Unit,
    onOpenFullSimulator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prediction = remember(student) { AcademicMlEngine.predict(student) }
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }

    // Personal Target Planner Interactive States
    var studyBoostHours by remember { mutableDoubleStateOf(2.0) }
    var attendanceBoostPct by remember { mutableDoubleStateOf(5.0) }

    val simulatedTargetScore = remember(student, studyBoostHours, attendanceBoostPct) {
        val newAtt = (student.attendancePct + attendanceBoostPct).coerceAtMost(100.0)
        val newStudy = (student.studyHoursPerWeek + studyBoostHours).coerceAtMost(25.0)
        val res = AcademicMlEngine.predictCustom(
            attendancePct = newAtt,
            studyHoursPerWeek = newStudy,
            midtermScore = student.midtermScore,
            assignmentScore = student.assignmentScore,
            quizScore = student.quizScore,
            mathScore = student.mathScore,
            scienceScore = student.scienceScore,
            englishScore = student.englishScore,
            historyScore = student.historyScore,
            extracurricularLevel = student.extracurricularLevel,
            parentalEducation = student.parentalEducation,
            socioEconomicStatus = student.socioEconomicStatus,
            internetAccess = student.internetAccess,
            previousTermGpa = student.previousTermGpa
        )
        res.predictedScore
    }
    val mlReport = remember(student) { AcademicMlEnsemble.evaluateComprehensive(student) }

    val riskAccentColor = when (prediction.riskLevel) {
        RiskLevel.AT_RISK -> CrimsonDanger
        RiskLevel.AVERAGE -> AmberWarning
        RiskLevel.GOOD -> TealGreen
        RiskLevel.EXCELLENT -> EmeraldGreen
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("student_parent_dashboard_view"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // Read-only Top Profile Bar with GlassCard
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .border(2.dp, riskAccentColor.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = student.name.take(2).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = student.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.2).sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Read-Only", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${student.studentId} • ${student.gradeLevel}-${student.section}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(36.dp).testTag("student_logout_btn")
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign Out", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sign Out", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Summarized Performance Overview Card with Glassmorphic Gradient & Animated Score
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = riskAccentColor,
                shape = RoundedCornerShape(22.dp),
                testTag = "student_performance_summary_card"
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PulsingRiskDot(color = riskAccentColor, size = 7.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ML Academic Performance Projection",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        RiskBadge(riskLevel = prediction.riskLevel)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnimatedScoreText(
                                    targetScore = prediction.predictedScore,
                                    suffix = "%",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 38.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-1).sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Grade ${prediction.letterGrade}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${prediction.confidencePct.toInt()}% ML Confidence Score",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val diff = prediction.predictedScore - prediction.baselineScore
                            Text(
                                text = if (diff >= 0) "+${diff.toInt()} pts above class baseline" else "${diff.toInt()} pts below class baseline",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (diff >= 0) EmeraldGreen else CrimsonDanger
                            )
                        }

                        RadialRiskGauge(
                            score = prediction.predictedScore,
                            confidencePct = prediction.confidencePct,
                            riskLevel = prediction.riskLevel,
                            modifier = Modifier.size(105.dp)
                        )
                    }
                }
            }
        }

        // Core Academic Metrics Grid (Read-Only)
        item {
            Text(
                text = "Current Academic Vitals & Compliance",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = (-0.1).sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    StudentVitalCard(
                        title = "Attendance Rate",
                        value = "${student.attendancePct.toInt()}%",
                        numericValue = student.attendancePct,
                        maxValue = 100.0,
                        statusText = if (student.attendancePct >= 85) "Excellent" else if (student.attendancePct >= 75) "Satisfactory" else "Needs Improvement",
                        icon = Icons.Default.CalendarToday,
                        isPositive = student.attendancePct >= 80,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    StudentVitalCard(
                        title = "Weekly Study",
                        value = "${student.studyHoursPerWeek} hrs",
                        numericValue = student.studyHoursPerWeek,
                        maxValue = 20.0,
                        statusText = if (student.studyHoursPerWeek >= 8) "Optimal Focus" else "Standard",
                        icon = Icons.Default.Timer,
                        isPositive = student.studyHoursPerWeek >= 5,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    StudentVitalCard(
                        title = "Midterm Exam",
                        value = "${student.midtermScore.toInt()}%",
                        numericValue = student.midtermScore,
                        maxValue = 100.0,
                        statusText = "Grade ${when {
                            student.midtermScore >= 90 -> "A"
                            student.midtermScore >= 80 -> "B"
                            student.midtermScore >= 70 -> "C"
                            else -> "D/F"
                        }}",
                        icon = Icons.Default.FactCheck,
                        isPositive = student.midtermScore >= 70,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    StudentVitalCard(
                        title = "Assignments Avg",
                        value = "${student.assignmentScore.toInt()}%",
                        numericValue = student.assignmentScore,
                        maxValue = 100.0,
                        statusText = "Coursework",
                        icon = Icons.Default.Assignment,
                        isPositive = student.assignmentScore >= 70,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Current Core Subject Grades with Animated Progress Bars
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current Subject Grades",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = (-0.2).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StudentSubjectRow("Mathematics", student.mathScore)
                    Spacer(modifier = Modifier.height(8.dp))
                    StudentSubjectRow("Science & Tech", student.scienceScore)
                    Spacer(modifier = Modifier.height(8.dp))
                    StudentSubjectRow("English Language & Lit", student.englishScore)
                    Spacer(modifier = Modifier.height(8.dp))
                    StudentSubjectRow("Social Studies / History", student.historyScore)
                }
            }
        }

        // Personalized Actionable Improvement Suggestions (AI Recommendations Engine)
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = AmberWarning,
                shape = RoundedCornerShape(20.dp),
                testTag = "personalized_recommendations_section"
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Actionable Improvement Suggestions",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = (-0.2).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Personalized strategies generated by AI recommendations engine",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (prediction.recommendations.isEmpty()) {
                        Text(
                            text = "Great job! Keep maintaining your current study discipline and attendance habits.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        prediction.recommendations.forEach { rec ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        when (rec.priority) {
                                                            1 -> CrimsonDanger.copy(alpha = 0.15f)
                                                            2 -> AmberWarning.copy(alpha = 0.15f)
                                                            else -> EmeraldGreen.copy(alpha = 0.15f)
                                                        }
                                                    )
                                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = when (rec.priority) {
                                                        1 -> "Priority High"
                                                        2 -> "Priority Medium"
                                                        else -> "Recommended"
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (rec.priority) {
                                                        1 -> CrimsonDanger
                                                        2 -> AmberWarning
                                                        else -> EmeraldGreen
                                                    }
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = rec.title,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Text(
                                            text = "+${rec.potentialScoreGain} pts est.",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldGreen
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = rec.description,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ML Behavioral Cluster & Learning Profile
        item {
            BehavioralClusterCard(cluster = mlReport.cluster)
        }

        // 3-Month Trajectory Forecast
        item {
            TrajectoryForecastCard(trajectory = mlReport.trajectory)
        }

        // Collaborative Peer Recommendations & Study Modules
        item {
            CollaborativeRecommenderCard(collab = mlReport.collaborativeRecommendations)
        }

        // Assigned Faculty Support & Interventions (Read-Only)
        if (interventions.isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Assigned Faculty Support Plans",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = (-0.2).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        interventions.forEach { item ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.actionType,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        StatusBadge(item.status)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${dateFormat.format(Date(item.date))} • Assigned to: ${item.assignedStaff}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.notes.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = item.notes,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Interactive Personal Grade Target Planner with Real-Time Animated Score
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = EmeraldGreen,
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Interactive Target Improvement Planner",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = (-0.2).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Simulate how enhancing your weekly study hours and attendance will boost your final grade",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val scoreGain = (simulatedTargetScore - prediction.predictedScore).coerceAtLeast(0.0)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = EmeraldGreen.copy(alpha = 0.12f)),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("New Projected Grade Score", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(2.dp))
                                AnimatedScoreText(
                                    targetScore = simulatedTargetScore,
                                    suffix = "%",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp
                                    ),
                                    color = EmeraldGreen
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EmeraldGreen)
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    "+${scoreGain.toInt()} pts gain",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text("Increase Weekly Study Time: +${studyBoostHours.toInt()} hrs/week", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Slider(
                        value = studyBoostHours.toFloat(),
                        onValueChange = { studyBoostHours = it.toDouble() },
                        valueRange = 0f..10f
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text("Improve Attendance: +${attendanceBoostPct.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Slider(
                        value = attendanceBoostPct.toFloat(),
                        onValueChange = { attendanceBoostPct = it.toDouble() },
                        valueRange = 0f..20f
                    )
                }
            }
        }

        // ML Prediction Explainability & Primary Factors Component
        item {
            PredictionExplainabilityCard(
                shapFactors = prediction.shapFactors,
                baselineScore = prediction.baselineScore,
                finalScore = prediction.predictedScore
            )
        }
    }
}
}

@Composable
private fun StudentVitalCard(
    title: String,
    value: String,
    numericValue: Double,
    maxValue: Double,
    statusText: String,
    icon: ImageVector,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    GlassCard(
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background((if (isPositive) MaterialTheme.colorScheme.primary else CrimsonDanger).copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (isPositive) MaterialTheme.colorScheme.primary else CrimsonDanger,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.3).sp,
                color = if (isPositive) MaterialTheme.colorScheme.onSurface else CrimsonDanger
            )
            Spacer(modifier = Modifier.height(6.dp))
            AnimatedProgressBar(
                progress = (numericValue / maxValue).toFloat().coerceIn(0f, 1f),
                barColor = if (isPositive) EmeraldGreen else CrimsonDanger,
                height = 5.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                statusText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isPositive) EmeraldGreen else CrimsonDanger
            )
        }
    }
}

@Composable
private fun StudentSubjectRow(
    subject: String,
    score: Double
) {
    val letter = when {
        score >= 90 -> "A"
        score >= 80 -> "B"
        score >= 70 -> "C"
        score >= 60 -> "D"
        else -> "F"
    }

    val barColor = when {
        score >= 80 -> EmeraldGreen
        score >= 65 -> TealGreen
        else -> CrimsonDanger
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(subject, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedProgressBar(
                progress = (score / 100.0).toFloat().coerceIn(0f, 1f),
                barColor = barColor,
                height = 6.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${score.toInt()}%",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(barColor.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = letter,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
            }
        }
    }
}
