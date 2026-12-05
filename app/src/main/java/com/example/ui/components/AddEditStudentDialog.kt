package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.SampleDataset
import com.example.data.StudentEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.EmeraldGreen

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditStudentDialog(
    studentToEdit: StudentEntity? = null,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    val isEdit = studentToEdit != null

    var name by remember { mutableStateOf(studentToEdit?.name ?: "") }
    var studentId by remember { mutableStateOf(studentToEdit?.studentId ?: "STU-2024${(100..999).random()}") }

    val gradeLevels = listOf("Grade 10", "Grade 11", "Grade 12")
    var selectedGrade by remember { mutableStateOf(studentToEdit?.gradeLevel ?: "Grade 10") }
    var gradeExpanded by remember { mutableStateOf(false) }

    val sections = listOf("A", "B", "C")
    var selectedSection by remember { mutableStateOf(studentToEdit?.section ?: "A") }
    var sectionExpanded by remember { mutableStateOf(false) }

    var attendance by remember { mutableStateOf((studentToEdit?.attendancePct ?: 85.0).toString()) }
    var studyHours by remember { mutableStateOf((studentToEdit?.studyHoursPerWeek ?: 6.0).toString()) }
    var midterm by remember { mutableStateOf((studentToEdit?.midtermScore ?: 75.0).toString()) }
    var assignments by remember { mutableStateOf((studentToEdit?.assignmentScore ?: 78.0).toString()) }
    var quizzes by remember { mutableStateOf((studentToEdit?.quizScore ?: 74.0).toString()) }
    var math by remember { mutableStateOf((studentToEdit?.mathScore ?: 75.0).toString()) }
    var science by remember { mutableStateOf((studentToEdit?.scienceScore ?: 75.0).toString()) }
    var english by remember { mutableStateOf((studentToEdit?.englishScore ?: 75.0).toString()) }
    var history by remember { mutableStateOf((studentToEdit?.historyScore ?: 75.0).toString()) }
    var gpa by remember { mutableStateOf((studentToEdit?.previousTermGpa ?: 3.0).toString()) }

    val extraCurrLevels = listOf("Low", "Medium", "High")
    var extracurricular by remember { mutableStateOf(studentToEdit?.extracurricularLevel ?: "Medium") }

    val parentEduLevels = listOf("High School", "Some College", "Bachelor's", "Master's/PhD")
    var parentEdu by remember { mutableStateOf(studentToEdit?.parentalEducation ?: "Bachelor's") }
    var parentEduExpanded by remember { mutableStateOf(false) }

    var internetAccess by remember { mutableStateOf(studentToEdit?.internetAccess ?: true) }
    var notes by remember { mutableStateOf(studentToEdit?.notes ?: "") }

    var nameError by remember { mutableStateOf(false) }

    // Helper to auto-fill form with realistic randomized student archetype
    fun applyRandomArchetype(profileType: String) {
        val randomProfile = SampleDataset.generateSingleRandomStudent(
            profileType = profileType,
            customId = if (isEdit) studentId else "STU-2024${(100..999).random()}"
        )
        if (!isEdit) {
            name = randomProfile.name
            studentId = randomProfile.studentId
            selectedGrade = randomProfile.gradeLevel
            selectedSection = randomProfile.section
        }
        attendance = randomProfile.attendancePct.toString()
        studyHours = randomProfile.studyHoursPerWeek.toString()
        midterm = randomProfile.midtermScore.toString()
        assignments = randomProfile.assignmentScore.toString()
        quizzes = randomProfile.quizScore.toString()
        math = randomProfile.mathScore.toString()
        science = randomProfile.scienceScore.toString()
        english = randomProfile.englishScore.toString()
        history = randomProfile.historyScore.toString()
        gpa = randomProfile.previousTermGpa.toString()
        extracurricular = randomProfile.extracurricularLevel
        parentEdu = randomProfile.parentalEducation
        internetAccess = randomProfile.internetAccess
        notes = randomProfile.notes.ifBlank { "Generated test archetype: $profileType" }
        nameError = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 640.dp)
                .padding(vertical = 16.dp)
                .testTag("dialog_add_edit_student")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isEdit) Icons.Default.Person else Icons.Default.PersonAdd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isEdit) "Edit Student Profile" else "Add New Student Record",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isEdit) "Update academic metrics & descriptors" else "Input custom details or auto-fill random details",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp).testTag("close_add_student_dialog")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Random Archetype Generator Banner
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("auto_fill_random_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = "Random Student",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto-Fill Random Student Profile",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap a preset to instantly populate with realistic synthetic data:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilterChip(
                                selected = false,
                                onClick = { applyRandomArchetype("RANDOM") },
                                label = { Text("Random", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("chip_fill_random")
                            )
                            FilterChip(
                                selected = false,
                                onClick = { applyRandomArchetype("HIGH_ACHIEVER") },
                                label = { Text("High Achiever", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(labelColor = EmeraldGreen),
                                modifier = Modifier.testTag("chip_fill_high_achiever")
                            )
                            FilterChip(
                                selected = false,
                                onClick = { applyRandomArchetype("AVERAGE") },
                                label = { Text("Average", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("chip_fill_average")
                            )
                            FilterChip(
                                selected = false,
                                onClick = { applyRandomArchetype("AT_RISK") },
                                label = { Text("At-Risk", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(labelColor = CrimsonDanger),
                                modifier = Modifier.testTag("chip_fill_at_risk")
                            )
                            FilterChip(
                                selected = false,
                                onClick = { applyRandomArchetype("ATTENDANCE_DEFICIT") },
                                label = { Text("Low Attendance", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(labelColor = AmberWarning),
                                modifier = Modifier.testTag("chip_fill_low_attendance")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section 1: Basic Identifiers
                Text(
                    text = "Basic Student Information",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) nameError = false
                    },
                    isError = nameError,
                    supportingText = if (nameError) { { Text("Student name cannot be empty") } } else null,
                    label = { Text("Full Student Name *") },
                    placeholder = { Text("e.g. Maya Chen, Lucas Dubois") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_student_name")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = studentId,
                        onValueChange = { studentId = it },
                        label = { Text("Student ID *") },
                        placeholder = { Text("e.g. STU-2024099") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_student_id")
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { studentId = "STU-2024${(100..999).random()}" },
                        modifier = Modifier.testTag("btn_roll_student_id")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Roll new ID", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Class & Section Row
                Row(modifier = Modifier.fillMaxWidth()) {
                    ExposedDropdownMenuBox(
                        expanded = gradeExpanded,
                        onExpandedChange = { gradeExpanded = !gradeExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedGrade,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Grade") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = gradeExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = gradeExpanded,
                            onDismissRequest = { gradeExpanded = false }
                        ) {
                            gradeLevels.forEach { g ->
                                DropdownMenuItem(
                                    text = { Text(g) },
                                    onClick = {
                                        selectedGrade = g
                                        gradeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ExposedDropdownMenuBox(
                        expanded = sectionExpanded,
                        onExpandedChange = { sectionExpanded = !sectionExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = selectedSection,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Section") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sectionExpanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = sectionExpanded,
                            onDismissRequest = { sectionExpanded = false }
                        ) {
                            sections.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s) },
                                    onClick = {
                                        selectedSection = s
                                        sectionExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Core Academic Drivers
                Text(
                    text = "Key Academic Performance Drivers",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = attendance,
                        onValueChange = { attendance = it },
                        label = { Text("Attendance %") },
                        placeholder = { Text("85.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_attendance")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = studyHours,
                        onValueChange = { studyHours = it },
                        label = { Text("Study (hrs/wk)") },
                        placeholder = { Text("6.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_study_hours")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = midterm,
                        onValueChange = { midterm = it },
                        label = { Text("Midterm Exam (0-100)") },
                        placeholder = { Text("75.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_midterm")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = gpa,
                        onValueChange = { gpa = it },
                        label = { Text("Prev Term GPA (0-4.0)") },
                        placeholder = { Text("3.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_gpa")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = assignments,
                        onValueChange = { assignments = it },
                        label = { Text("Assignment Avg (0-100)") },
                        placeholder = { Text("78.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_assignments")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = quizzes,
                        onValueChange = { quizzes = it },
                        label = { Text("Quiz Avg (0-100)") },
                        placeholder = { Text("74.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("input_quizzes")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 3: Subject Breakdown
                Text(
                    text = "Core Subject Breakdown",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = math,
                        onValueChange = { math = it },
                        label = { Text("Mathematics") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = science,
                        onValueChange = { science = it },
                        label = { Text("Science") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = english,
                        onValueChange = { english = it },
                        label = { Text("English") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = history,
                        onValueChange = { history = it },
                        label = { Text("History / Social") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 4: Context & Environment
                Text(
                    text = "Contextual & Support Environment",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Extracurricular Chips
                Text("Extracurricular Engagement:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    extraCurrLevels.forEach { level ->
                        FilterChip(
                            selected = extracurricular == level,
                            onClick = { extracurricular = level },
                            label = { Text(level, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Parental Education Dropdown
                ExposedDropdownMenuBox(
                    expanded = parentEduExpanded,
                    onExpandedChange = { parentEduExpanded = !parentEduExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = parentEdu,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Parental Education Level") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = parentEduExpanded) },
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true).fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = parentEduExpanded,
                        onDismissRequest = { parentEduExpanded = false }
                    ) {
                        parentEduLevels.forEach { level ->
                            DropdownMenuItem(
                                text = { Text(level) },
                                onClick = {
                                    parentEdu = level
                                    parentEduExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Digital / Home Internet Access", fontSize = 13.sp)
                    Switch(
                        checked = internetAccess,
                        onCheckedChange = { internetAccess = it }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Educator / Counselor Notes") },
                    placeholder = { Text("e.g. Shows strong interest in STEM; needs attendance monitoring.") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_cancel_add_student")
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                nameError = true
                                return@Button
                            }
                            val entity = StudentEntity(
                                id = studentToEdit?.id ?: 0,
                                studentId = studentId.ifBlank { "STU-${(1000..9999).random()}" },
                                name = name.trim(),
                                gradeLevel = selectedGrade,
                                section = selectedSection,
                                attendancePct = (attendance.toDoubleOrNull() ?: 85.0).coerceIn(0.0, 100.0),
                                studyHoursPerWeek = (studyHours.toDoubleOrNull() ?: 6.0).coerceIn(0.0, 40.0),
                                midtermScore = (midterm.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                                assignmentScore = (assignments.toDoubleOrNull() ?: 78.0).coerceIn(0.0, 100.0),
                                quizScore = (quizzes.toDoubleOrNull() ?: 74.0).coerceIn(0.0, 100.0),
                                mathScore = (math.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                                scienceScore = (science.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                                englishScore = (english.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                                historyScore = (history.toDoubleOrNull() ?: 75.0).coerceIn(0.0, 100.0),
                                extracurricularLevel = extracurricular,
                                parentalEducation = parentEdu,
                                socioEconomicStatus = "Middle",
                                internetAccess = internetAccess,
                                previousTermGpa = (gpa.toDoubleOrNull() ?: 3.0).coerceIn(0.0, 4.0),
                                notes = notes,
                                lastUpdated = System.currentTimeMillis()
                            )
                            onSave(entity)
                        },
                        modifier = Modifier.testTag("save_student_button")
                    ) {
                        Text(if (isEdit) "Update Profile" else "Save Student Record")
                    }
                }
            }
        }
    }
}
