package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.InterventionEntity
import com.example.data.StudentEntity
import com.example.data.StudentRepository
import com.example.ml.AcademicMlEngine
import com.example.ml.PredictionResult
import com.example.ml.RiskLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserRole(val label: String, val description: String) {
    TEACHER("Teacher View", "Cohort management, student grades & interventions"),
    ADMIN("Admin / Principal View", "Institution-wide KPIs, benchmarks & batch controls"),
    STUDENT_PARENT("Student & Parent Portal", "Individual performance summary, target planner & tips")
}

data class DashboardMetrics(
    val totalStudents: Int = 0,
    val averageScore: Double = 0.0,
    val atRiskCount: Int = 0,
    val atRiskPercentage: Double = 0.0,
    val averageAttendance: Double = 0.0,
    val averageStudyHours: Double = 0.0,
    val highAchieversCount: Int = 0,
    val activeInterventionsCount: Int = 0
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudentRepository

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = StudentRepository(db.studentDao())
    }

    val allStudents: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allInterventions: StateFlow<List<InterventionEntity>> = repository.allInterventions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // User Role Selection
    private val _currentRole = MutableStateFlow(UserRole.TEACHER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    // Light / Dark Theme State (Default to Light Mode as requested, with instant toggle)
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setThemeMode(isDark: Boolean) {
        _isDarkMode.value = isDark
    }

    // Class Filter ("All Classes", "Grade 10-A", "Grade 10-B", etc.)
    private val _selectedClass = MutableStateFlow("All Classes")
    val selectedClass: StateFlow<String> = _selectedClass.asStateFlow()

    // Risk Filter ("All", "At-Risk", "Average", "Good", "Excellent")
    private val _selectedRiskFilter = MutableStateFlow("All")
    val selectedRiskFilter: StateFlow<String> = _selectedRiskFilter.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered Students List
    val filteredStudents: StateFlow<List<StudentEntity>> = combine(
        allStudents,
        _selectedClass,
        _selectedRiskFilter,
        _searchQuery
    ) { list, cls, risk, query ->
        list.filter { student ->
            val matchClass = if (cls == "All Classes") true else "${student.gradeLevel}-${student.section}" == cls
            val matchQuery = if (query.isBlank()) true else {
                student.name.contains(query, ignoreCase = true) ||
                student.studentId.contains(query, ignoreCase = true)
            }
            val matchRisk = if (risk == "All") true else {
                val pred = AcademicMlEngine.predict(student)
                when (risk) {
                    "At-Risk" -> pred.riskLevel == RiskLevel.AT_RISK
                    "Average" -> pred.riskLevel == RiskLevel.AVERAGE
                    "Good" -> pred.riskLevel == RiskLevel.GOOD
                    "Excellent" -> pred.riskLevel == RiskLevel.EXCELLENT
                    else -> true
                }
            }
            matchClass && matchQuery && matchRisk
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Dashboard Metrics
    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        filteredStudents,
        allInterventions
    ) { students, interventions ->
        if (students.isEmpty()) {
            DashboardMetrics()
        } else {
            val predictions = students.map { AcademicMlEngine.predict(it) }
            val avgScore = predictions.map { it.predictedScore }.average()
            val atRisk = predictions.count { it.riskLevel == RiskLevel.AT_RISK }
            val highAchievers = predictions.count { it.riskLevel == RiskLevel.EXCELLENT }
            val avgAtt = students.map { it.attendancePct }.average()
            val avgStudy = students.map { it.studyHoursPerWeek }.average()

            DashboardMetrics(
                totalStudents = students.size,
                averageScore = avgScore,
                atRiskCount = atRisk,
                atRiskPercentage = (atRisk.toDouble() / students.size * 100.0),
                averageAttendance = avgAtt,
                averageStudyHours = avgStudy,
                highAchieversCount = highAchievers,
                activeInterventionsCount = interventions.count { it.status != "Completed" }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardMetrics()
    )

    // Dialog & Navigation Selection States
    var selectedStudentForDetail = MutableStateFlow<StudentEntity?>(null)
    var studentToEdit = MutableStateFlow<StudentEntity?>(null)
    var studentForIntervention = MutableStateFlow<Pair<StudentEntity, String>?>(null) // Student + initial action
    var showAddStudentDialog = MutableStateFlow(false)
    var showCsvDialog = MutableStateFlow(false)
    var showRoleSelectorDialog = MutableStateFlow(false)

    // Student & Parent Portal Selected Student ID & Login Session
    private val _portalStudentId = MutableStateFlow<String>("")
    val portalStudentId: StateFlow<String> = _portalStudentId.asStateFlow()

    private val _loggedInStudent = MutableStateFlow<StudentEntity?>(null)
    val loggedInStudent: StateFlow<StudentEntity?> = _loggedInStudent.asStateFlow()

    private val _loginErrorMessage = MutableStateFlow<String?>(null)
    val loginErrorMessage: StateFlow<String?> = _loginErrorMessage.asStateFlow()

    // Simulator Interactive Parameters
    val simAttendance = MutableStateFlow(82.0)
    val simStudyHours = MutableStateFlow(6.0)
    val simMidterm = MutableStateFlow(74.0)
    val simAssignments = MutableStateFlow(76.0)
    val simQuizzes = MutableStateFlow(72.0)
    val simMath = MutableStateFlow(75.0)
    val simScience = MutableStateFlow(75.0)
    val simEnglish = MutableStateFlow(75.0)
    val simHistory = MutableStateFlow(75.0)
    val simGpa = MutableStateFlow(3.0)
    val simInternet = MutableStateFlow(true)
    val simExtracurricular = MutableStateFlow("Medium")
    val simParentEdu = MutableStateFlow("Bachelor's")

    // Simulator Active Target Student (if loaded from roster)
    val simLoadedStudentName = MutableStateFlow<String?>(null)

    fun setRole(role: UserRole) {
        _currentRole.value = role
    }

    fun setSelectedClass(cls: String) {
        _selectedClass.value = cls
    }

    fun setSelectedRiskFilter(risk: String) {
        _selectedRiskFilter.value = risk
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setPortalStudentId(id: String) {
        _portalStudentId.value = id
    }

    fun loginStudent(studentIdQuery: String): Boolean {
        val trimmed = studentIdQuery.trim()
        if (trimmed.isBlank()) {
            _loginErrorMessage.value = "Please enter your unique Student ID (e.g. STU-2024001)"
            return false
        }
        // Strictly authenticates ONLY by exact unique student ID (no login by student name permitted)
        val found = allStudents.value.find {
            it.studentId.equals(trimmed, ignoreCase = true)
        }
        return if (found != null) {
            _loggedInStudent.value = found
            _portalStudentId.value = found.studentId
            _loginErrorMessage.value = null
            true
        } else {
            _loginErrorMessage.value = "Invalid Student ID '$trimmed'. Access is restricted strictly to registered Student Unique IDs."
            false
        }
    }

    fun logoutStudent() {
        _loggedInStudent.value = null
        _loginErrorMessage.value = null
    }

    fun loadStudentIntoSimulator(student: StudentEntity) {
        simLoadedStudentName.value = student.name
        simAttendance.value = student.attendancePct
        simStudyHours.value = student.studyHoursPerWeek
        simMidterm.value = student.midtermScore
        simAssignments.value = student.assignmentScore
        simQuizzes.value = student.quizScore
        simMath.value = student.mathScore
        simScience.value = student.scienceScore
        simEnglish.value = student.englishScore
        simHistory.value = student.historyScore
        simGpa.value = student.previousTermGpa
        simInternet.value = student.internetAccess
        simExtracurricular.value = student.extracurricularLevel
        simParentEdu.value = student.parentalEducation
    }

    fun resetSimulatorToDefaults() {
        simLoadedStudentName.value = null
        simAttendance.value = 82.0
        simStudyHours.value = 6.0
        simMidterm.value = 74.0
        simAssignments.value = 76.0
        simQuizzes.value = 72.0
        simMath.value = 75.0
        simScience.value = 75.0
        simEnglish.value = 75.0
        simHistory.value = 75.0
        simGpa.value = 3.0
        simInternet.value = true
        simExtracurricular.value = "Medium"
        simParentEdu.value = "Bachelor's"
    }

    fun saveStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            if (student.id == 0L) {
                repository.insertStudent(student)
            } else {
                repository.updateStudent(student)
            }
        }
    }

    fun addRandomStudent(profileType: String = "RANDOM", onAdded: ((StudentEntity) -> Unit)? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val randomStudent = com.example.data.SampleDataset.generateSingleRandomStudent(profileType)
            val newId = repository.insertStudent(randomStudent)
            val inserted = randomStudent.copy(id = newId)
            onAdded?.invoke(inserted)
        }
    }

    fun generateRandomStudentProfile(profileType: String = "RANDOM"): StudentEntity {
        return com.example.data.SampleDataset.generateSingleRandomStudent(profileType)
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteStudent(student)
        }
    }

    fun importCsvStudents(students: List<StudentEntity>) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertAll(students)
        }
    }

    fun resetToSampleData() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetToSampleData(200)
        }
    }

    fun logIntervention(intervention: InterventionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertIntervention(intervention)
        }
    }

    fun deleteIntervention(intervention: InterventionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteIntervention(intervention)
        }
    }
}
