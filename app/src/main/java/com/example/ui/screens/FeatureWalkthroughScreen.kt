package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.TealGreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class FullscreenFeature(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconColor: Color,
    val highlightBadge: String,
    val keyPoints: List<Pair<String, String>>
)

@Composable
fun FeatureWalkthroughScreen(
    onContinueToLogin: () -> Unit,
    isDarkMode: Boolean = false,
    onToggleTheme: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val features = remember {
        listOf(
            FullscreenFeature(
                title = "ML Predictive Analytics Engine",
                subtitle = "On-device Gradient Boosted & Logistic regression ensemble forecasting final grades with 95% confidence intervals.",
                icon = Icons.Default.Psychology,
                iconColor = IndigoPrimary,
                highlightBadge = "Real-Time Inference",
                keyPoints = listOf(
                    "Grade Projection" to "Calculates accurate end-of-term score ranges weeks before finals.",
                    "At-Risk Detection" to "Flags critical drop-offs in attendance and assignment performance early.",
                    "SHAP Factor Importance" to "Identifies the exact top weighted variables driving each student's outcome."
                )
            ),
            FullscreenFeature(
                title = "Interactive What-If Simulator",
                subtitle = "Live simulation sandbox allowing educators and students to test hypothetical academic interventions.",
                icon = Icons.Default.Tune,
                iconColor = TealGreen,
                highlightBadge = "Goal Optimization",
                keyPoints = listOf(
                    "Study Hours & Attendance" to "Simulate how +4 hours/week of study moves risk level from Critical to Safe.",
                    "Minimum Pass Targets" to "Compute exact minimum score needed on upcoming midterms or finals to pass.",
                    "Personalized Action Plans" to "Formulate concrete, measurable milestones for parent-teacher conferences."
                )
            ),
            FullscreenFeature(
                title = "At-Risk Early Intervention Watchlist",
                subtitle = "Proactive multi-tier intervention tracker managing academic recovery across classes.",
                icon = Icons.Default.WarningAmber,
                iconColor = AmberWarning,
                highlightBadge = "Proactive Support",
                keyPoints = listOf(
                    "Tier 1 to Tier 3 Triage" to "Segment cohorts into Normal, Moderate Monitoring, and Critical Risk.",
                    "Assigned Case Management" to "Log tutoring, academic counseling, and attendance follow-ups.",
                    "Resolution Tracking" to "Track outcomes from Planned to In Progress to Verified Recovery."
                )
            ),
            FullscreenFeature(
                title = "Multi-Role Academic Portal",
                subtitle = "Dedicated high-efficiency workflows for Teachers, Institutional Administrators, and Students & Parents.",
                icon = Icons.Default.Groups,
                iconColor = Color(0xFF6366F1),
                highlightBadge = "Tailored Views",
                keyPoints = listOf(
                    "Faculty & Teachers" to "Live roster filtering by grade and risk, instant student drill-downs, and notes.",
                    "School Administrators" to "Campus-wide pass rates, KPI distribution charts, and bulk CSV operations.",
                    "Students & Parents" to "Private progress cards, transparent metrics, and self-guided improvement goals."
                )
            ),
            FullscreenFeature(
                title = "100% Offline-First Architecture",
                subtitle = "Zero cloud dependency with local Room SQL database, instant computation, and CSV data mobility.",
                icon = Icons.Default.OfflineBolt,
                iconColor = EmeraldGreen,
                highlightBadge = "Privacy & Speed",
                keyPoints = listOf(
                    "Instant Local Execution" to "Full ML inference executes with zero latency and complete data privacy.",
                    "CSV Import & Export" to "Bulk export cohort analyses or load institutional student rosters seamlessly.",
                    "Pre-Loaded Cohorts" to "Pre-seeded with 200 synthetic student profiles covering diverse performance curves."
                )
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { features.size })
    val coroutineScope = rememberCoroutineScope()
    var isAutoPlayActive by remember { mutableStateOf(true) }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()

    // Pause auto-sliding when user is actively dragging/swiping
    LaunchedEffect(isDragged) {
        if (isDragged) {
            isAutoPlayActive = false
        }
    }

    // Automatic page sliding effect (every 4 seconds)
    LaunchedEffect(pagerState.currentPage, isAutoPlayActive) {
        if (isAutoPlayActive) {
            delay(4000L)
            val nextPage = (pagerState.currentPage + 1) % features.size
            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("features_walkthrough_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Logo Brand
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(IndigoPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = IndigoPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "EduPredict",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Key Feature Walkthrough",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Top Actions: AutoPlay toggle, Light/Dark theme toggle, and Skip button
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // AutoPlay indicator / toggle
                    IconButton(
                        onClick = { isAutoPlayActive = !isAutoPlayActive },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (isAutoPlayActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isAutoPlayActive) "Pause auto-slide" else "Resume auto-slide",
                            tint = if (isAutoPlayActive) IndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Light / Dark Theme Mode Toggle
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("theme_toggle_walkthrough")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    TextButton(
                        onClick = onContinueToLogin,
                        modifier = Modifier.testTag("skip_to_login_button")
                    ) {
                        Text(
                            text = "Skip to Login",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Auto-advance progress indicator line
            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1).toFloat() / features.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Fullscreen Sliding Horizontal Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("features_horizontal_pager")
            ) { pageIndex ->
                val feature = features[pageIndex]
                FullscreenFeatureSlide(feature = feature, pageIndex = pageIndex, totalPages = features.size)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Navigation Controls & Page Dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous button
                OutlinedButton(
                    onClick = {
                        coroutineScope.launch {
                            val prevPage = (pagerState.currentPage - 1).coerceAtLeast(0)
                            pagerState.animateScrollToPage(prevPage)
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("walkthrough_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Previous slide",
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Page Indicator Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    repeat(features.size) { index ->
                        val isSelected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (isSelected) 24.dp else 8.dp,
                            animationSpec = tween(300),
                            label = "dotWidth"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            animationSpec = tween(300),
                            label = "dotColor"
                        )

                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(RoundedCornerShape(4.dp))
                                .background(dotColor)
                                .clickable {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(index)
                                    }
                                }
                        )
                    }
                }

                // Next or Get Started Button
                val isLastPage = pagerState.currentPage == features.size - 1
                Button(
                    onClick = {
                        if (isLastPage) {
                            onContinueToLogin()
                        } else {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("walkthrough_next_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isLastPage) "Get Started" else "Next",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun FullscreenFeatureSlide(
    feature: FullscreenFeature,
    pageIndex: Int,
    totalPages: Int,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Hero Icon with Gradient Halo
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(feature.iconColor.copy(alpha = 0.12f))
                .border(
                    BorderStroke(1.5.dp, feature.iconColor.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = feature.icon,
                contentDescription = null,
                tint = feature.iconColor,
                modifier = Modifier.size(42.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Badge Pill & Step Counter
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(feature.iconColor.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = feature.highlightBadge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = feature.iconColor
                )
            }

            Text(
                text = "Feature ${pageIndex + 1} of $totalPages",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big Display Feature Title
        Text(
            text = feature.title,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            letterSpacing = (-0.3).sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtitle Description
        Text(
            text = feature.subtitle,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // 3 Key Capability Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            feature.keyPoints.forEach { (heading, desc) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(feature.iconColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = feature.iconColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = heading,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = desc,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
