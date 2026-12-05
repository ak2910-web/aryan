package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.CrisisAlert
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudentEntity
import com.example.ui.MainViewModel
import com.example.ui.UserRole
import com.example.ui.components.AddEditStudentDialog
import com.example.ui.components.CsvExportImportDialog
import com.example.ui.components.LogInterventionDialog
import com.example.ui.components.RoleSelectorDialog
import com.example.ui.components.StudentDetailDialog
import com.example.ui.screens.AtRiskWatchlistScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FeatureWalkthroughScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MlIntelligenceScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentParentPortalScreen
import com.example.ui.screens.StudentsListScreen
import com.example.ui.screens.WhatIfSimulatorScreen
import com.example.ui.theme.MyApplicationTheme
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Info

enum class AppScreenState {
    SPLASH,
    FEATURES,
    LOGIN,
    MAIN_APP
}

enum class AppTab(val title: String, val icon: ImageVector, val tag: String) {
    DASHBOARD("Analytics", Icons.Default.Analytics, "tab_dashboard"),
    STUDENTS("Students", Icons.Default.People, "tab_students"),
    WATCHLIST("At-Risk", Icons.Default.CrisisAlert, "tab_watchlist"),
    SIMULATOR("Simulator", Icons.Default.AutoGraph, "tab_simulator"),
    ML_STUDIO("ML Models", Icons.Default.Psychology, "tab_ml_studio"),
    PORTAL("Portal", Icons.Default.Person, "tab_portal")
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
            MyApplicationTheme(darkTheme = isDarkMode) {
                val context = LocalContext.current
                var currentScreen by remember { mutableStateOf(AppScreenState.SPLASH) }

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
                    },
                    label = "mainScreenTransition"
                ) { targetState ->
                    when (targetState) {
                        AppScreenState.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = {
                                    currentScreen = AppScreenState.FEATURES
                                }
                            )
                        }
                        AppScreenState.FEATURES -> {
                            FeatureWalkthroughScreen(
                                onContinueToLogin = {
                                    currentScreen = AppScreenState.LOGIN
                                },
                                isDarkMode = isDarkMode,
                                onToggleTheme = { viewModel.toggleTheme() }
                            )
                        }
                        AppScreenState.LOGIN -> {
                            LoginScreen(
                                viewModel = viewModel,
                                onLoginSuccessful = {
                                    currentScreen = AppScreenState.MAIN_APP
                                },
                                onBackToFeatures = {
                                    currentScreen = AppScreenState.FEATURES
                                }
                            )
                        }
                        AppScreenState.MAIN_APP -> {
                            var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
                            val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
                            val allStudents by viewModel.allStudents.collectAsStateWithLifecycle()
                            val allInterventions by viewModel.allInterventions.collectAsStateWithLifecycle()
                            val loggedInStudent by viewModel.loggedInStudent.collectAsStateWithLifecycle()

                            // Dialog States
                            val selectedDetailStudent by viewModel.selectedStudentForDetail.collectAsStateWithLifecycle()
                            val studentToEdit by viewModel.studentToEdit.collectAsStateWithLifecycle()
                            val studentForIntervention by viewModel.studentForIntervention.collectAsStateWithLifecycle()
                            val showAddStudent by viewModel.showAddStudentDialog.collectAsStateWithLifecycle()
                            val showCsvDialog by viewModel.showCsvDialog.collectAsStateWithLifecycle()
                            val showRoleDialog by viewModel.showRoleSelectorDialog.collectAsStateWithLifecycle()

                            var menuExpanded by remember { mutableStateOf(false) }

                            Scaffold(
                                topBar = {
                                    CenterAlignedTopAppBar(
                                        title = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.School,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = if (currentRole == UserRole.STUDENT_PARENT) "EduPredict • Student" else "EduPredict",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 17.sp,
                                                    letterSpacing = (-0.3).sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        },
                                        actions = {
                                            // Theme Toggle Button (1-tap Light/Dark Mode)
                                            IconButton(
                                                onClick = { viewModel.toggleTheme() },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .testTag("top_theme_toggle_btn")
                                            ) {
                                                Icon(
                                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                    contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            // Role Quick Button Pill
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                                    .clickable { viewModel.showRoleSelectorDialog.value = true }
                                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                                    .testTag("top_role_pill")
                                            ) {
                                                Text(
                                                    text = when (currentRole) {
                                                        UserRole.TEACHER -> "Teacher"
                                                        UserRole.ADMIN -> "Admin"
                                                        UserRole.STUDENT_PARENT -> "Student/Parent"
                                                    },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    letterSpacing = 0.2.sp,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }

                                            Box {
                                                IconButton(
                                                    onClick = { menuExpanded = true },
                                                    modifier = Modifier.testTag("top_menu_button")
                                                ) {
                                                    Icon(Icons.Default.MoreVert, contentDescription = "More Options")
                                                }

                                                DropdownMenu(
                                                    expanded = menuExpanded,
                                                    onDismissRequest = { menuExpanded = false }
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text(if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode") },
                                                        leadingIcon = {
                                                            Icon(
                                                                if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                                contentDescription = null
                                                            )
                                                        },
                                                        onClick = {
                                                            menuExpanded = false
                                                            viewModel.toggleTheme()
                                                        }
                                                    )

                                                    DropdownMenuItem(
                                                        text = { Text("Switch Role (Teacher/Admin/Student)") },
                                                        leadingIcon = { Icon(Icons.Default.School, contentDescription = null) },
                                                        onClick = {
                                                            menuExpanded = false
                                                            viewModel.showRoleSelectorDialog.value = true
                                                        }
                                                    )

                                                    DropdownMenuItem(
                                                        text = { Text("Platform Features Walkthrough") },
                                                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                                        onClick = {
                                                            menuExpanded = false
                                                            currentScreen = AppScreenState.FEATURES
                                                        }
                                                    )

                                                    if (currentRole != UserRole.STUDENT_PARENT) {
                                                        DropdownMenuItem(
                                                            text = { Text("CSV Bulk Data") },
                                                            leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                viewModel.showCsvDialog.value = true
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Reset Sample Dataset (200)") },
                                                            leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                viewModel.resetToSampleData()
                                                                Toast.makeText(context, "Reset dataset to 200 synthetic student records.", Toast.LENGTH_SHORT).show()
                                                            }
                                                        )
                                                    }

                                                    DropdownMenuItem(
                                                        text = { Text("Sign Out / Switch Account") },
                                                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                                        onClick = {
                                                            menuExpanded = false
                                                            viewModel.logoutStudent()
                                                            currentScreen = AppScreenState.LOGIN
                                                        }
                                                    )
                                                }
                                            }
                                        },
                                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    )
                                },
                                bottomBar = {
                                    // In Teacher or Admin mode, show all navigation tabs.
                                    // In Student/Parent mode, show focused student tabs
                                    if (currentRole != UserRole.STUDENT_PARENT) {
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 3.dp,
                                            modifier = Modifier.testTag("bottom_nav_bar")
                                        ) {
                                            AppTab.values().forEach { tab ->
                                                NavigationBarItem(
                                                    selected = currentTab == tab,
                                                    onClick = { currentTab = tab },
                                                    icon = { Icon(tab.icon, contentDescription = tab.title) },
                                                    label = { Text(tab.title, fontSize = 11.sp, fontWeight = if (currentTab == tab) FontWeight.Bold else FontWeight.Medium) },
                                                    modifier = Modifier.testTag(tab.tag)
                                                )
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) { innerPadding ->
                                Box(modifier = Modifier.padding(innerPadding)) {
                                    if (currentRole == UserRole.STUDENT_PARENT) {
                                        // Dedicated Read-Only Student & Parent View
                                        StudentParentPortalScreen(
                                            viewModel = viewModel,
                                            onOpenFullSimulator = { student ->
                                                viewModel.loadStudentIntoSimulator(student)
                                                currentTab = AppTab.SIMULATOR
                                            }
                                        )
                                    } else {
                                        when (currentTab) {
                                            AppTab.DASHBOARD -> {
                                                DashboardScreen(
                                                    viewModel = viewModel,
                                                    onNavigateToWatchlist = { currentTab = AppTab.WATCHLIST },
                                                    onNavigateToStudents = { currentTab = AppTab.STUDENTS },
                                                    onStudentClick = { student ->
                                                        viewModel.selectedStudentForDetail.value = student
                                                    }
                                                )
                                            }
                                            AppTab.STUDENTS -> {
                                                StudentsListScreen(
                                                    viewModel = viewModel,
                                                    onStudentClick = { student ->
                                                        viewModel.selectedStudentForDetail.value = student
                                                    },
                                                    onLogIntervention = { student ->
                                                        viewModel.studentForIntervention.value = Pair(student, "Attendance Mentoring")
                                                    },
                                                    onSimulate = { student ->
                                                        viewModel.loadStudentIntoSimulator(student)
                                                        currentTab = AppTab.SIMULATOR
                                                    },
                                                    onAddStudent = {
                                                        viewModel.showAddStudentDialog.value = true
                                                    }
                                                )
                                            }
                                            AppTab.WATCHLIST -> {
                                                AtRiskWatchlistScreen(
                                                    viewModel = viewModel,
                                                    onStudentClick = { student ->
                                                        viewModel.selectedStudentForDetail.value = student
                                                    },
                                                    onLogIntervention = { student, action ->
                                                        viewModel.studentForIntervention.value = Pair(student, action)
                                                    }
                                                )
                                            }
                                            AppTab.SIMULATOR -> {
                                                WhatIfSimulatorScreen(
                                                    viewModel = viewModel
                                                )
                                            }
                                            AppTab.ML_STUDIO -> {
                                                MlIntelligenceScreen(
                                                    viewModel = viewModel,
                                                    onStudentClick = { student ->
                                                        viewModel.selectedStudentForDetail.value = student
                                                    }
                                                )
                                            }
                                            AppTab.PORTAL -> {
                                                StudentParentPortalScreen(
                                                    viewModel = viewModel,
                                                    onOpenFullSimulator = { student ->
                                                        viewModel.loadStudentIntoSimulator(student)
                                                        currentTab = AppTab.SIMULATOR
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Student Detail Dialog (Teacher / Admin only)
                            if (selectedDetailStudent != null && currentRole != UserRole.STUDENT_PARENT) {
                                val s = selectedDetailStudent!!
                                val studentInterventions = remember(s, allInterventions) {
                                    allInterventions.filter { it.studentId == s.studentId }
                                }

                                StudentDetailDialog(
                                    student = s,
                                    interventions = studentInterventions,
                                    onDismiss = { viewModel.selectedStudentForDetail.value = null },
                                    onEdit = {
                                        val target = s
                                        viewModel.selectedStudentForDetail.value = null
                                        viewModel.studentToEdit.value = target
                                    },
                                    onSimulate = {
                                        val target = s
                                        viewModel.selectedStudentForDetail.value = null
                                        viewModel.loadStudentIntoSimulator(target)
                                        currentTab = AppTab.SIMULATOR
                                    },
                                    onLogIntervention = { action ->
                                        val target = s
                                        viewModel.selectedStudentForDetail.value = null
                                        viewModel.studentForIntervention.value = Pair(target, action)
                                    },
                                    onDeleteIntervention = { item ->
                                        viewModel.deleteIntervention(item)
                                    }
                                )
                            }

                            // Add / Edit Student Dialog (Teacher / Admin only)
                            if ((showAddStudent || studentToEdit != null) && currentRole != UserRole.STUDENT_PARENT) {
                                AddEditStudentDialog(
                                    studentToEdit = studentToEdit,
                                    onDismiss = {
                                        viewModel.showAddStudentDialog.value = false
                                        viewModel.studentToEdit.value = null
                                    },
                                    onSave = { entity ->
                                        viewModel.saveStudent(entity)
                                        viewModel.showAddStudentDialog.value = false
                                        viewModel.studentToEdit.value = null
                                        Toast.makeText(context, "Student record saved!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }

                            // Log Intervention Dialog (Teacher / Admin only)
                            if (studentForIntervention != null && currentRole != UserRole.STUDENT_PARENT) {
                                val (student, initialAction) = studentForIntervention!!
                                LogInterventionDialog(
                                    student = student,
                                    initialActionType = initialAction,
                                    onDismiss = { viewModel.studentForIntervention.value = null },
                                    onSave = { intervention ->
                                        viewModel.logIntervention(intervention)
                                        viewModel.studentForIntervention.value = null
                                        Toast.makeText(context, "Intervention logged for ${student.name}!", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }

                            // CSV Export & Bulk Import Dialog (Teacher / Admin only)
                            if (showCsvDialog && currentRole != UserRole.STUDENT_PARENT) {
                                CsvExportImportDialog(
                                    students = allStudents,
                                    onDismiss = { viewModel.showCsvDialog.value = false },
                                    onImportStudents = { imported ->
                                        viewModel.importCsvStudents(imported)
                                        viewModel.showCsvDialog.value = false
                                    }
                                )
                            }

                            // Role Selector Dialog
                            if (showRoleDialog) {
                                RoleSelectorDialog(
                                    currentRole = currentRole,
                                    onRoleSelected = { role ->
                                        viewModel.setRole(role)
                                    },
                                    onDismiss = { viewModel.showRoleSelectorDialog.value = false }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

