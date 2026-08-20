package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.StudentEntity

@Composable
fun CsvExportImportDialog(
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onImportStudents: (List<StudentEntity>) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Export, 1: Import

    // Pre-generate CSV string
    val csvExportString = remember(students) {
        val sb = StringBuilder()
        sb.append("student_id,name,grade,section,attendance,study_hours,midterm,assignments,quizzes,math,science,english,history,gpa\n")
        students.forEach { s ->
            sb.append("${s.studentId},${s.name},${s.gradeLevel},${s.section},${s.attendancePct},${s.studyHoursPerWeek},${s.midtermScore},${s.assignmentScore},${s.quizScore},${s.mathScore},${s.scienceScore},${s.englishScore},${s.historyScore},${s.previousTermGpa}\n")
        }
        sb.toString()
    }

    var csvInputText by remember { mutableStateOf("") }
    var importStatusMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("dialog_csv_export_import")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Student Data Bulk Management",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Export cohort database or batch import CSV student records",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Export CSV (${students.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Bulk Import CSV") }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTab == 0) {
                    // Export Tab
                    Text(
                        text = "Formatted CSV Academic Dataset",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = csvExportString.take(1500) + if (csvExportString.length > 1500) "\n... (${students.size} total rows)" else "",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("EduPredict Students CSV", csvExportString)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied ${students.size} student records to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth().testTag("copy_csv_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Copy Complete CSV to Clipboard")
                    }
                } else {
                    // Import Tab
                    Text(
                        text = "Paste CSV Data or use Sample Format:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Columns: student_id, name, grade, section, attendance, study_hours, midterm, assignments, quizzes, math, science, english, history, gpa",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = csvInputText,
                        onValueChange = { csvInputText = it },
                        placeholder = { Text("Paste CSV text with headers...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            csvInputText = """student_id,name,grade,section,attendance,study_hours,midterm,assignments,quizzes,math,science,english,history,gpa
STU-2024501,Marcus Vance,Grade 11,A,94.5,12.0,91.0,89.5,92.0,95.0,90.0,88.0,92.0,3.85
STU-2024502,Serena Thorne,Grade 11,B,58.0,2.0,46.0,52.0,48.0,40.0,45.0,55.0,50.0,1.85
STU-2024503,Liam Chen,Grade 10,A,82.0,6.5,74.0,78.0,72.0,76.0,75.0,80.0,72.0,2.90"""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Insert Sample CSV Template", fontSize = 12.sp)
                    }

                    if (importStatusMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = importStatusMessage!!,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (csvInputText.isBlank()) {
                                importStatusMessage = "Please paste CSV lines first."
                                return@Button
                            }
                            val parsed = parseCsv(csvInputText)
                            if (parsed.isNotEmpty()) {
                                onImportStudents(parsed)
                                Toast.makeText(context, "Successfully imported ${parsed.size} students!", Toast.LENGTH_SHORT).show()
                                onDismiss()
                            } else {
                                importStatusMessage = "Failed to parse CSV. Check column headers format."
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("execute_import_csv_button")
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Process and Import Records")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

private fun parseCsv(csv: String): List<StudentEntity> {
    val lines = csv.lines().map { it.trim() }.filter { it.isNotBlank() }
    if (lines.size <= 1) return emptyList()

    val results = mutableListOf<StudentEntity>()
    // Check if line 0 is header
    val startIdx = if (lines[0].startsWith("student_id", ignoreCase = true) || lines[0].startsWith("id", ignoreCase = true)) 1 else 0

    for (i in startIdx until lines.size) {
        val parts = lines[i].split(",").map { it.trim() }
        if (parts.size >= 6) {
            val studentId = parts.getOrNull(0) ?: "STU-2024${(100..999).random()}"
            val name = parts.getOrNull(1) ?: "Unknown Student"
            val grade = parts.getOrNull(2) ?: "Grade 10"
            val section = parts.getOrNull(3) ?: "A"
            val att = parts.getOrNull(4)?.toDoubleOrNull() ?: 80.0
            val study = parts.getOrNull(5)?.toDoubleOrNull() ?: 5.0
            val midterm = parts.getOrNull(6)?.toDoubleOrNull() ?: 70.0
            val assign = parts.getOrNull(7)?.toDoubleOrNull() ?: 72.0
            val quiz = parts.getOrNull(8)?.toDoubleOrNull() ?: 70.0
            val math = parts.getOrNull(9)?.toDoubleOrNull() ?: midterm
            val sci = parts.getOrNull(10)?.toDoubleOrNull() ?: midterm
            val eng = parts.getOrNull(11)?.toDoubleOrNull() ?: midterm
            val hist = parts.getOrNull(12)?.toDoubleOrNull() ?: midterm
            val gpa = parts.getOrNull(13)?.toDoubleOrNull() ?: 2.8

            results.add(
                StudentEntity(
                    studentId = studentId,
                    name = name,
                    gradeLevel = grade,
                    section = section,
                    attendancePct = att.coerceIn(0.0, 100.0),
                    studyHoursPerWeek = study.coerceIn(0.0, 40.0),
                    midtermScore = midterm.coerceIn(0.0, 100.0),
                    assignmentScore = assign.coerceIn(0.0, 100.0),
                    quizScore = quiz.coerceIn(0.0, 100.0),
                    mathScore = math.coerceIn(0.0, 100.0),
                    scienceScore = sci.coerceIn(0.0, 100.0),
                    englishScore = eng.coerceIn(0.0, 100.0),
                    historyScore = hist.coerceIn(0.0, 100.0),
                    extracurricularLevel = "Medium",
                    parentalEducation = "Bachelor's",
                    socioEconomicStatus = "Middle",
                    internetAccess = true,
                    previousTermGpa = gpa.coerceIn(0.0, 4.0),
                    notes = "Imported from CSV"
                )
            )
        }
    }
    return results
}
