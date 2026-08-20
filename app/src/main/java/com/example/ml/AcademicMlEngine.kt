package com.example.ml

import com.example.data.StudentEntity
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class RiskLevel(val label: String, val colorHex: Long) {
    EXCELLENT("Excellent", 0xFF10B981), // Emerald Green
    GOOD("Good / On-Track", 0xFF0D9488), // Teal
    AVERAGE("Average / Monitoring", 0xFFF59E0B), // Amber
    AT_RISK("At-Risk / Critical", 0xFFEF4444) // Red
}

data class ShapFactor(
    val featureName: String,
    val rawValueString: String,
    val impactPoints: Double, // +/- points compared to population baseline
    val isPositive: Boolean,
    val category: String, // "Attendance", "Study Time", "Exam History", "Coursework", "Environment"
    val explanation: String
)

data class AcademicRecommendation(
    val priority: Int,
    val category: String,
    val title: String,
    val description: String,
    val potentialScoreGain: Double,
    val iconName: String
)

data class SubjectInsight(
    val subject: String,
    val score: Double,
    val status: String // "Strength", "Target", "Concern"
)

data class PredictionResult(
    val predictedScore: Double,
    val letterGrade: String,
    val riskLevel: RiskLevel,
    val confidencePct: Double,
    val baselineScore: Double = 72.0, // Population benchmark average
    val shapFactors: List<ShapFactor>,
    val recommendations: List<AcademicRecommendation>,
    val subjectInsights: List<SubjectInsight>,
    val attendanceRiskScore: Double, // 0 - 100
    val academicMomentum: Double // -10.0 to +10.0
)

object AcademicMlEngine {

    const val POPULATION_BASELINE = 72.0

    fun predict(student: StudentEntity): PredictionResult {
        return predictCustom(
            attendancePct = student.attendancePct,
            studyHoursPerWeek = student.studyHoursPerWeek,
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
    }

    fun predictCustom(
        attendancePct: Double,
        studyHoursPerWeek: Double,
        midtermScore: Double,
        assignmentScore: Double,
        quizScore: Double,
        mathScore: Double,
        scienceScore: Double,
        englishScore: Double,
        historyScore: Double,
        extracurricularLevel: String,
        parentalEducation: String,
        socioEconomicStatus: String,
        internetAccess: Boolean,
        previousTermGpa: Double
    ): PredictionResult {
        // Feature 1: Attendance Component
        // Baseline expectation is 85%. Non-linear penalty below 75%.
        val attDelta = attendancePct - 85.0
        val attImpact = when {
            attendancePct >= 95.0 -> 4.5 + (attendancePct - 95.0) * 0.3
            attendancePct >= 85.0 -> attDelta * 0.45
            attendancePct >= 70.0 -> attDelta * 0.70
            else -> -10.5 + (attendancePct - 70.0) * 0.95 // steep drop for severe absenteeism
        }

        // Feature 2: Midterm Exam Component (Baseline 72.0)
        val midtermDelta = midtermScore - 72.0
        val midtermImpact = midtermDelta * 0.38

        // Feature 3: Continuous Assessment (Assignments & Quizzes) (Baseline 72.0)
        val courseworkAvg = (assignmentScore * 0.6 + quizScore * 0.4)
        val courseworkDelta = courseworkAvg - 72.0
        val courseworkImpact = courseworkDelta * 0.22

        // Feature 4: Study Hours Component
        // Baseline expectation is 6.0 hours/week. Log-scaled benefit.
        val studyImpact = when {
            studyHoursPerWeek >= 6.0 -> {
                val excess = studyHoursPerWeek - 6.0
                min(8.0, excess * 0.55 + ln(1.0 + excess * 0.3) * 1.8)
            }
            else -> {
                val deficit = 6.0 - studyHoursPerWeek
                -(deficit * 1.5)
            }
        }

        // Feature 5: Historical GPA (Baseline 2.8 / 4.0 -> ~70%)
        val gpaDelta = previousTermGpa - 2.8
        val gpaImpact = gpaDelta * 3.5

        // Feature 6: Environment & Support (Extracurricular, Parent Edu, Internet)
        var envImpact = 0.0
        when (extracurricularLevel) {
            "High" -> envImpact += 1.2
            "Medium" -> envImpact += 0.5
            "Low" -> envImpact -= 0.8
        }
        when (parentalEducation) {
            "Master's/PhD" -> envImpact += 1.5
            "Bachelor's" -> envImpact += 0.8
            "Some College" -> envImpact += 0.2
            "High School" -> envImpact -= 0.9
        }
        if (!internetAccess) {
            envImpact -= 2.2
        }

        // Feature 7: Subject-Specific Variance interaction
        val subjectScores = listOf(mathScore, scienceScore, englishScore, historyScore)
        val subjectAvg = subjectScores.average()
        val subjectVarianceImpact = (subjectAvg - midtermScore) * 0.15

        // Total Raw Prediction
        val rawScore = POPULATION_BASELINE + attImpact + midtermImpact + courseworkImpact + studyImpact + gpaImpact + envImpact + subjectVarianceImpact
        val finalScore = rawScore.coerceIn(5.0, 100.0).roundTo(1)

        // Letter Grade
        val letterGrade = when {
            finalScore >= 93.0 -> "A+"
            finalScore >= 88.0 -> "A"
            finalScore >= 83.0 -> "B+"
            finalScore >= 78.0 -> "B"
            finalScore >= 73.0 -> "C+"
            finalScore >= 68.0 -> "C"
            finalScore >= 60.0 -> "D"
            else -> "F"
        }

        // Risk Level
        val riskLevel = when {
            finalScore >= 88.0 -> RiskLevel.EXCELLENT
            finalScore >= 75.0 -> RiskLevel.GOOD
            finalScore >= 60.0 -> RiskLevel.AVERAGE
            else -> RiskLevel.AT_RISK
        }

        // Confidence estimation (higher when metrics are concordant and data is full)
        val metricSpread = max(abs(midtermScore - courseworkAvg), abs(midtermScore - subjectAvg))
        val confidencePct = (96.0 - min(18.0, metricSpread * 0.35)).coerceIn(80.0, 98.5).roundTo(1)

        // Attendance Risk Index
        val attendanceRisk = (100.0 - attendancePct).coerceIn(0.0, 100.0)

        // Academic Momentum
        val academicMomentum = (finalScore - (previousTermGpa / 4.0 * 100.0)).coerceIn(-25.0, 25.0).roundTo(1)

        // SHAP Factors Construction
        val shapList = mutableListOf<ShapFactor>()

        // 1. Midterm
        shapList.add(
            ShapFactor(
                featureName = "Midterm Exam Score",
                rawValueString = "${midtermScore.roundTo(1)}%",
                impactPoints = midtermImpact.roundTo(2),
                isPositive = midtermImpact >= 0,
                category = "Exam History",
                explanation = if (midtermImpact >= 0)
                    "Midterm performance provides a strong positive foundation (+${midtermImpact.roundTo(1)} pts)."
                else
                    "Lower midterm grade is currently dragging down the final projection by ${abs(midtermImpact).roundTo(1)} pts."
            )
        )

        // 2. Attendance
        shapList.add(
            ShapFactor(
                featureName = "Attendance Rate",
                rawValueString = "${attendancePct.roundTo(1)}%",
                impactPoints = attImpact.roundTo(2),
                isPositive = attImpact >= 0,
                category = "Attendance",
                explanation = if (attImpact >= 0)
                    "Consistent classroom attendance (${attendancePct.roundTo(1)}%) boosts retention and participation."
                else
                    "Attendance deficit (${attendancePct.roundTo(1)}%) heavily penalizes predicted outcome (-${abs(attImpact).roundTo(1)} pts)."
            )
        )

        // 3. Continuous Coursework
        shapList.add(
            ShapFactor(
                featureName = "Assignments & Quizzes",
                rawValueString = "${courseworkAvg.roundTo(1)}%",
                impactPoints = courseworkImpact.roundTo(2),
                isPositive = courseworkImpact >= 0,
                category = "Coursework",
                explanation = if (courseworkImpact >= 0)
                    "Regular homework and quiz completion reinforces conceptual mastery (+${courseworkImpact.roundTo(1)} pts)."
                else
                    "Incomplete or sub-optimal assignment scores lower performance baseline by ${abs(courseworkImpact).roundTo(1)} pts."
            )
        )

        // 4. Study Hours
        shapList.add(
            ShapFactor(
                featureName = "Weekly Study Hours",
                rawValueString = "${studyHoursPerWeek.roundTo(1)} hrs/wk",
                impactPoints = studyImpact.roundTo(2),
                isPositive = studyImpact >= 0,
                category = "Study Time",
                explanation = if (studyImpact >= 0)
                    "Dedication of ${studyHoursPerWeek.roundTo(1)} hrs/week of self-study adds valuable score stability."
                else
                    "Low study time (${studyHoursPerWeek.roundTo(1)} hrs/wk vs 6h norm) creates an academic deficit (-${abs(studyImpact).roundTo(1)} pts)."
            )
        )

        // 5. Prior GPA
        shapList.add(
            ShapFactor(
                featureName = "Historical GPA",
                rawValueString = "${previousTermGpa.roundTo(2)} / 4.0",
                impactPoints = gpaImpact.roundTo(2),
                isPositive = gpaImpact >= 0,
                category = "Academic Baseline",
                explanation = if (gpaImpact >= 0)
                    "Strong cumulative GPA history demonstrates sustained academic capability."
                else
                    "Past academic struggle creates lingering foundational learning gaps."
            )
        )

        // 6. Support & Resources
        shapList.add(
            ShapFactor(
                featureName = "Support & Learning Access",
                rawValueString = if (internetAccess) "Online Enabled" else "Limited Access",
                impactPoints = envImpact.roundTo(2),
                isPositive = envImpact >= 0,
                category = "Environment",
                explanation = if (envImpact >= 0)
                    "Supportive learning environment and resources provide positive uplift."
                else
                    "Limited digital access or support buffers present minor friction points."
            )
        )

        // Sort SHAP factors by absolute impact magnitude
        val sortedShap = shapList.sortedByDescending { abs(it.impactPoints) }

        // Subject Insights
        val subjectInsights = listOf(
            SubjectInsight("Mathematics", mathScore, getSubjectStatus(mathScore, midtermScore)),
            SubjectInsight("Science", scienceScore, getSubjectStatus(scienceScore, midtermScore)),
            SubjectInsight("English Language", englishScore, getSubjectStatus(englishScore, midtermScore)),
            SubjectInsight("Social Studies / History", historyScore, getSubjectStatus(historyScore, midtermScore))
        )

        // Recommendations Engine
        val recommendations = generateRecommendations(
            attendancePct = attendancePct,
            studyHours = studyHoursPerWeek,
            midtermScore = midtermScore,
            assignmentScore = assignmentScore,
            mathScore = mathScore,
            scienceScore = scienceScore,
            englishScore = englishScore,
            historyScore = historyScore,
            riskLevel = riskLevel
        )

        return PredictionResult(
            predictedScore = finalScore,
            letterGrade = letterGrade,
            riskLevel = riskLevel,
            confidencePct = confidencePct,
            shapFactors = sortedShap,
            recommendations = recommendations,
            subjectInsights = subjectInsights,
            attendanceRiskScore = attendanceRisk,
            academicMomentum = academicMomentum
        )
    }

    private fun getSubjectStatus(subjectScore: Double, baseline: Double): String {
        return when {
            subjectScore >= 85.0 -> "Strength"
            subjectScore < 60.0 -> "Concern"
            subjectScore < baseline - 6.0 -> "Target"
            else -> "On Track"
        }
    }

    private fun generateRecommendations(
        attendancePct: Double,
        studyHours: Double,
        midtermScore: Double,
        assignmentScore: Double,
        mathScore: Double,
        scienceScore: Double,
        englishScore: Double,
        historyScore: Double,
        riskLevel: RiskLevel
    ): List<AcademicRecommendation> {
        val recs = mutableListOf<AcademicRecommendation>()
        var priorityCounter = 1

        // 1. Attendance Intervention
        if (attendancePct < 78.0) {
            val potential = if (attendancePct < 65.0) 6.5 else 4.0
            recs.add(
                AcademicRecommendation(
                    priority = priorityCounter++,
                    category = "Attendance",
                    title = "Structured Attendance Contract",
                    description = "Attendance is currently at ${attendancePct.roundTo(1)}%. Recommend morning homeroom check-in, parent notification on absence, and peer attendance buddy.",
                    potentialScoreGain = potential,
                    iconName = "event_available"
                )
            )
        }

        // 2. Study Hours Boost
        if (studyHours < 5.0) {
            val targetHours = (studyHours + 3.5).roundToInt()
            recs.add(
                AcademicRecommendation(
                    priority = priorityCounter++,
                    category = "Study Habit",
                    title = "Targeted Study Schedule (+${targetHours}h/wk)",
                    description = "Increasing weekly focused study from ${studyHours.roundTo(1)}h to ${targetHours}h using Pomodoro blocks (25m study/5m break) can close key conceptual gaps.",
                    potentialScoreGain = 4.8,
                    iconName = "schedule"
                )
            )
        }

        // 3. Subject-Specific Remediation
        val lowestSubject = listOf(
            Pair("Mathematics", mathScore),
            Pair("Science", scienceScore),
            Pair("English", englishScore),
            Pair("History", historyScore)
        ).minByOrNull { it.second }

        if (lowestSubject != null && lowestSubject.second < 68.0) {
            recs.add(
                AcademicRecommendation(
                    priority = priorityCounter++,
                    category = "Remedial Tutoring",
                    title = "Peer Tutoring in ${lowestSubject.first}",
                    description = "${lowestSubject.first} is trailing at ${lowestSubject.second.roundTo(1)}%. Enroll in bi-weekly after-school remedial workshops with teacher assistance.",
                    potentialScoreGain = 5.2,
                    iconName = "school"
                )
            )
        }

        // 4. Assignment Completion
        if (assignmentScore < 72.0) {
            recs.add(
                AcademicRecommendation(
                    priority = priorityCounter++,
                    category = "Coursework",
                    title = "Homework Scaffold & Checkpoints",
                    description = "Break large project assignments into 3 milestone checkpoints with early drafts submitted 48 hours before deadline.",
                    potentialScoreGain = 3.5,
                    iconName = "assignment_turned_in"
                )
            )
        }

        // 5. Enrichment for High Achievers
        if (riskLevel == RiskLevel.EXCELLENT && recs.isEmpty()) {
            recs.add(
                AcademicRecommendation(
                    priority = 1,
                    category = "Advanced Placement",
                    title = "Honors / AP Extension Modules",
                    description = "Student demonstrates outstanding mastery (90%+). Recommend advanced project coursework, Olympiad competitions, or peer mentor leadership roles.",
                    potentialScoreGain = 2.0,
                    iconName = "military_tech"
                )
            )
        }

        if (recs.isEmpty()) {
            recs.add(
                AcademicRecommendation(
                    priority = 1,
                    category = "Maintenance",
                    title = "Maintain Steady Academic Rhythm",
                    description = "Student is well-balanced across subjects. Continue regular revision schedule and monitor upcoming term exams.",
                    potentialScoreGain = 1.5,
                    iconName = "check_circle"
                )
            )
        }

        return recs.take(4)
    }

    private fun Double.roundTo(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return kotlin.math.round(this * multiplier) / multiplier
    }
}
