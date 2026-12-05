package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEngine
import com.example.ui.MainViewModel
import com.example.ui.components.StudentCard

enum class StudentSortOrder(val label: String) {
    NAME_ASC("Name (A-Z)"),
    SCORE_DESC("Predicted Score (High → Low)"),
    SCORE_ASC("Predicted Score (Low → High / At-Risk first)"),
    ATTENDANCE_ASC("Attendance (Lowest first)"),
    STUDY_HOURS_ASC("Study Hours (Lowest first)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsListScreen(
    viewModel: MainViewModel,
    onStudentClick: (StudentEntity) -> Unit,
    onLogIntervention: (StudentEntity) -> Unit,
    onSimulate: (StudentEntity) -> Unit,
    onAddStudent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val students by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedClass by viewModel.selectedClass.collectAsStateWithLifecycle()
    val selectedRiskFilter by viewModel.selectedRiskFilter.collectAsStateWithLifecycle()

    var sortOrder by remember { mutableStateOf(StudentSortOrder.SCORE_ASC) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var randomMenuExpanded by remember { mutableStateOf(false) }

    val sortedStudents = remember(students, sortOrder) {
        when (sortOrder) {
            StudentSortOrder.NAME_ASC -> students.sortedBy { it.name }
            StudentSortOrder.SCORE_DESC -> students.sortedByDescending { AcademicMlEngine.predict(it).predictedScore }
            StudentSortOrder.SCORE_ASC -> students.sortedBy { AcademicMlEngine.predict(it).predictedScore }
            StudentSortOrder.ATTENDANCE_ASC -> students.sortedBy { it.attendancePct }
            StudentSortOrder.STUDY_HOURS_ASC -> students.sortedBy { it.studyHoursPerWeek }
        }
    }

    val classList = listOf("All Classes", "Grade 10-A", "Grade 10-B", "Grade 11-A", "Grade 11-B", "Grade 12-A", "Grade 12-B")
    val riskFilters = listOf("All", "At-Risk", "Average", "Good", "Excellent")

    Scaffold(
        floatingActionButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Random Student Generator Button
                Box {
                    FloatingActionButton(
                        onClick = { randomMenuExpanded = true },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.testTag("fab_quick_random_student")
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = "Add Random Student")
                    }

                    DropdownMenu(
                        expanded = randomMenuExpanded,
                        onDismissRequest = { randomMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Add Random Student") },
                            leadingIcon = { Icon(Icons.Default.Casino, contentDescription = null) },
                            onClick = {
                                randomMenuExpanded = false
                                viewModel.addRandomStudent("RANDOM") { added ->
                                    Toast.makeText(context, "Added random student: ${added.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add High Achiever") },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                            onClick = {
                                randomMenuExpanded = false
                                viewModel.addRandomStudent("HIGH_ACHIEVER") { added ->
                                    Toast.makeText(context, "Added high achiever: ${added.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Add At-Risk Student") },
                            leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            onClick = {
                                randomMenuExpanded = false
                                viewModel.addRandomStudent("AT_RISK") { added ->
                                    Toast.makeText(context, "Added at-risk student: ${added.name}", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }

                // Primary Add New Student Button
                ExtendedFloatingActionButton(
                    onClick = onAddStudent,
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = "Add Student") },
                    text = { Text("Add Student", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_student")
                )
            }
        },
        modifier = modifier.testTag("students_list_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 16.dp)
            ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search by student name or ID...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_student_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Class Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().testTag("filter_class_row")
            ) {
                items(classList) { cls ->
                    FilterChip(
                        selected = selectedClass == cls,
                        onClick = { viewModel.setSelectedClass(cls) },
                        label = { Text(cls, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Risk Tier Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().testTag("filter_risk_row")
            ) {
                items(riskFilters) { risk ->
                    FilterChip(
                        selected = selectedRiskFilter == risk,
                        onClick = { viewModel.setSelectedRiskFilter(risk) },
                        label = { Text(risk, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Count & Sort Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${sortedStudents.size} Students found",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box {
                    OutlinedButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier.height(34.dp).testTag("sort_button")
                    ) {
                        Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(sortOrder.label.split("(")[0].trim(), fontSize = 11.sp)
                    }

                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        StudentSortOrder.values().forEach { order ->
                            DropdownMenuItem(
                                text = { Text(order.label, fontSize = 12.sp) },
                                onClick = {
                                    sortOrder = order
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Students List
            if (sortedStudents.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No students match the criteria.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Try clearing filters or search keywords.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = sortedStudents,
                        key = { it.id }
                    ) { student ->
                        StudentCard(
                            student = student,
                            onClick = { onStudentClick(student) },
                            onLogIntervention = { onLogIntervention(student) },
                            onSimulate = { onSimulate(student) }
                        )
                    }
                }
            }
        }
    }
}
}

