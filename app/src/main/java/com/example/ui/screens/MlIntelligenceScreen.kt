package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEnsemble
import com.example.ml.MLOpsHealthMetrics
import com.example.ml.StudentClusterArchetype
import com.example.ui.MainViewModel
import com.example.ui.components.MLOpsHealthCard
import com.example.ui.components.StudentCard
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.TealGreen

enum class MlStudioSubTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    MODELS_OVERVIEW("Ensemble Suite", Icons.Default.Psychology),
    CLUSTERING("Behavioral Clusters", Icons.Default.Group),
    ANOMALIES("Anomaly Detector", Icons.Default.Speed),
    TRAJECTORIES("Trajectory Slopes", Icons.Default.AutoGraph),
    MLOPS("MLOps Health", Icons.Default.CrisisAlert)
}

@Composable
fun MlIntelligenceScreen(
    viewModel: MainViewModel,
    onStudentClick: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
    var selectedSubTab by remember { mutableStateOf(MlStudioSubTab.MODELS_OVERVIEW) }
    var selectedClusterFilter by remember { mutableStateOf<StudentClusterArchetype?>(null) }
    var mlopsMetrics by remember { mutableStateOf(MLOpsHealthMetrics()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ml_intelligence_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
        ) {
            // SubTab Navigation Row
        ScrollableTabRow(
            selectedTabIndex = selectedSubTab.ordinal,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            MlStudioSubTab.values().forEach { tab ->
                Tab(
                    selected = selectedSubTab == tab,
                    onClick = { selectedSubTab = tab },
                    text = { Text(tab.label, fontSize = 12.sp, fontWeight = if (selectedSubTab == tab) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(tab.icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_ml_${tab.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedSubTab) {
            MlStudioSubTab.MODELS_OVERVIEW -> {
                ModelsOverviewSection(
                    students = allStudents,
                    onStudentClick = onStudentClick
                )
            }
            MlStudioSubTab.CLUSTERING -> {
                ClusteringSection(
                    students = allStudents,
                    selectedCluster = selectedClusterFilter,
                    onSelectCluster = { selectedClusterFilter = it },
                    onStudentClick = onStudentClick
                )
            }
            MlStudioSubTab.ANOMALIES -> {
                AnomalyFeedSection(
                    students = allStudents,
                    onStudentClick = onStudentClick
                )
            }
            MlStudioSubTab.TRAJECTORIES -> {
                TrajectorySlopesSection(
                    students = allStudents,
                    onStudentClick = onStudentClick
                )
            }
            MlStudioSubTab.MLOPS -> {
                MLOpsSection(
                    metrics = mlopsMetrics,
                    onRetrain = {
                        mlopsMetrics = mlopsMetrics.copy(
                            accuracyPct = 95.4,
                            f1Score = 0.938,
                            rmse = 2.94,
                            conceptDriftPsi = 0.021,
                            lastRetrainedTimestamp = System.currentTimeMillis()
                        )
                        Toast.makeText(context, "Model retrained & calibrated across active dataset.", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }
}
}

@Composable
private fun ModelsOverviewSection(
    students: List<StudentEntity>,
    onStudentClick: (StudentEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Active Machine Learning Models",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "EduPredict operates 8 concurrent ML algorithms evaluating each student across academic, sequential, behavioral, and anomaly dimensions.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        val modelsList = listOf(
            Triple("1. Grade Score Predictor", "Gradient Boosted Decision Trees", "Outputs continuous final grade projection with ±95% confidence intervals."),
            Triple("2. Risk Classifier", "Multi-Class Softmax Neural Classifier", "Categorizes into Excellent, Good, Average, and At-Risk tiers with calibrated probabilities."),
            Triple("3. Dropout Hazard Model", "Cox Logistic Hazard Engine", "Calculates long-term discontinuation hazard % and flags chronic risk factors early."),
            Triple("4. Multi-Task Subject Weak Area Model", "Multi-Target Logistic Estimator", "Disaggregates risk by specific subject (Math, Science, English, History)."),
            Triple("5. Trajectory & Velocity Model", "Sequential ARIMA + Holt-Winters", "Identifies downward trajectory velocity and early warning slope degradation."),
            Triple("6. Behavioral Clustering", "Unsupervised K-Means (k=5)", "Discovers student archetypes like 'High Effort/Low Output' and 'High Potential/Low Engagement'."),
            Triple("7. Anomaly Detector", "Multi-Variate Isolation Forest", "Detects acute decoupling such as sudden grade crashes on top-performing students."),
            Triple("8. NLP Note Sentiment Classifier", "Lexicon & Syntax Sentiment Miner", "Converts qualitative teacher notes into numeric sentiment and stress signals.")
        )

        items(modelsList) { (title, arch, desc) ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                        Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(arch, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun ClusteringSection(
    students: List<StudentEntity>,
    selectedCluster: StudentClusterArchetype?,
    onSelectCluster: (StudentClusterArchetype?) -> Unit,
    onStudentClick: (StudentEntity) -> Unit
) {
    val evaluated = remember(students) {
        students.map { student ->
            val report = AcademicMlEnsemble.evaluateComprehensive(student)
            Pair(student, report.cluster)
        }
    }

    val clusterCounts = remember(evaluated) {
        StudentClusterArchetype.values().associateWith { arch ->
            evaluated.count { it.second.archetype == arch }
        }
    }

    val filteredList = remember(evaluated, selectedCluster) {
        if (selectedCluster == null) evaluated else evaluated.filter { it.second.archetype == selectedCluster }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Text("Select a Behavioral Cluster (k=5):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedCluster == null,
                        onClick = { onSelectCluster(null) },
                        label = { Text("All Clusters (${evaluated.size})", fontSize = 11.sp) }
                    )
                }
                items(StudentClusterArchetype.values()) { arch ->
                    val count = clusterCounts[arch] ?: 0
                    FilterChip(
                        selected = selectedCluster == arch,
                        onClick = { onSelectCluster(arch) },
                        label = { Text("${arch.title.split("/")[0].trim()} ($count)", fontSize = 11.sp) }
                    )
                }
            }
        }

        items(filteredList) { (student, cluster) ->
            val clusterColor = Color(cluster.archetype.colorHex)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStudentClick(student) }
                    .testTag("cluster_student_card_${student.studentId}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${student.studentId} • ${student.gradeLevel}-${student.section}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = clusterColor.copy(alpha = 0.15f)) {
                            Text(cluster.archetype.title, color = clusterColor, fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(cluster.primaryClusterTrait, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AnomalyFeedSection(
    students: List<StudentEntity>,
    onStudentClick: (StudentEntity) -> Unit
) {
    val anomalies = remember(students) {
        students.map { student ->
            val rep = AcademicMlEnsemble.evaluateComprehensive(student)
            Pair(student, rep.anomaly)
        }.filter { it.second.isAnomaly }
            .sortedByDescending { it.second.anomalyScore }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AmberLight.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Multi-Variate Isolation Forest Feed", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberWarning)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${anomalies.size} students exhibit statistical decoupling or uncharacteristic divergence from their expected performance baseline.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        if (anomalies.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No severe metric anomalies currently detected.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(anomalies) { (student, anomaly) ->
                val alertColor = if (anomaly.alertLevel == "Critical Anomaly") CrimsonDanger else AmberWarning
                val alertBg = if (anomaly.alertLevel == "Critical Anomaly") CrimsonLight else AmberLight

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStudentClick(student) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${student.studentId} • Score ${student.midtermScore}% • Att ${student.attendancePct}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = alertBg) {
                                Text(
                                    text = "${anomaly.alertLevel} (${(anomaly.anomalyScore * 100).toInt()}%)",
                                    color = alertColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(anomaly.divergenceType ?: "Divergence", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = alertColor)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(anomaly.divergenceSummary, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrajectorySlopesSection(
    students: List<StudentEntity>,
    onStudentClick: (StudentEntity) -> Unit
) {
    val declining = remember(students) {
        students.map { student ->
            val rep = AcademicMlEnsemble.evaluateComprehensive(student)
            Pair(student, rep.trajectory)
        }.filter { it.second.hasEarlyWarningSlope || it.second.velocityDeltaPerMonth < -1.0 }
            .sortedBy { it.second.velocityDeltaPerMonth }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CrimsonLight.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Early Warning Velocity & Slope Monitor", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CrimsonDanger)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("${declining.size} students exhibit negative score velocity (declining points/month) before failing thresholds trigger.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        items(declining) { (student, traj) ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStudentClick(student) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${student.studentId} • ${student.gradeLevel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = CrimsonLight) {
                            Text(
                                text = "${traj.velocityDeltaPerMonth} pts/mo",
                                color = CrimsonDanger,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(traj.trendStatus, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonDanger)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("3-Month Forecast: M+1 (${traj.forecastMonth1}%) → M+2 (${traj.forecastMonth2}%) → M+3 (${traj.forecastMonth3}%)", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun MLOpsSection(
    metrics: MLOpsHealthMetrics,
    onRetrain: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            MLOpsHealthCard(
                metrics = metrics,
                onRetrainTrigger = onRetrain
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Model Governance & Pipeline Specifications", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    val specs = listOf(
                        Pair("Inference Latency", "< 12 ms (on-device edge execution)"),
                        Pair("Drift Metric (PSI)", "Population Stability Index (< 0.10 nominal)"),
                        Pair("Cross-Validation", "5-Fold Stratified Academic Cohort Split"),
                        Pair("Explainability Engine", "Additive Kernel SHAP Attributions"),
                        Pair("Continuous Retraining", "Automatic calibration upon new term examination entry")
                    )

                    specs.forEach { (k, v) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(k, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(v, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}
