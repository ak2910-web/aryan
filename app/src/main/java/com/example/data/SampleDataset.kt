package com.example.data

import kotlin.random.Random

object SampleDataset {

    private val FIRST_NAMES = listOf(
        "Aarav", "Aditi", "Alexander", "Amara", "Carlos", "Chloe", "Daniel", "Elena",
        "Ethan", "Fatima", "Gabriel", "Grace", "Hassan", "Isabella", "James", "Jasmine",
        "Kai", "Layla", "Liam", "Maya", "Noah", "Olivia", "Priya", "Rafael",
        "Samantha", "Tariq", "Valentina", "William", "Yuki", "Zayd", "Aiden", "Ava",
        "Benjamin", "Camila", "David", "Emma", "Felix", "Gia", "Henry", "Ivy",
        "Jordan", "Keira", "Leo", "Mia", "Nathan", "Nora", "Oliver", "Penelope",
        "Quinn", "Rohan", "Sophia", "Thomas", "Uma", "Victor", "Zara", "Lucas"
    )

    private val LAST_NAMES = listOf(
        "Patel", "Johnson", "Garcia", "Kim", "Smith", "Rodriguez", "Chen", "Williams",
        "Al-Mansoor", "Martinez", "Nguyen", "Brown", "Taylor", "Anderson", "Thomas", "Jackson",
        "White", "Harris", "Martin", "Thompson", "Gupta", "Hernandez", "Lopez", "Gonzalez",
        "Wilson", "Lee", "Perez", "Clark", "Lewis", "Robinson", "Walker", "Young", "Hall"
    )

    private val CLASSES = listOf(
        Pair("Grade 10", "A"),
        Pair("Grade 10", "B"),
        Pair("Grade 11", "A"),
        Pair("Grade 11", "B"),
        Pair("Grade 12", "A"),
        Pair("Grade 12", "B")
    )

    private val PARENT_EDU = listOf("High School", "Some College", "Bachelor's", "Master's/PhD")
    private val SES = listOf("Low", "Middle", "High")
    private val EXTRA_CURR = listOf("Low", "Medium", "High")

    fun generateInitialStudents(count: Int = 200): List<StudentEntity> {
        val random = Random(42) // Fixed seed for reproducible sample dataset
        val list = mutableListOf<StudentEntity>()

        for (i in 1..count) {
            val studentId = "STU-${2024000 + i}"
            val firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.size)]
            val lastName = LAST_NAMES[random.nextInt(LAST_NAMES.size)]
            val fullName = "$firstName $lastName"
            val classPair = CLASSES[(i - 1) % CLASSES.size]

            // Create archetypes: 25% High Achievers, 45% Average/Good, 20% Moderate Risk, 10% High Risk
            val archetype = random.nextDouble()
            val (baseAttendance, baseStudyHrs, baseMidterm, baseAssign, baseGpa) = when {
                archetype < 0.25 -> {
                    // High Achiever
                    Quint(
                        attendance = 92.0 + random.nextDouble() * 7.5,
                        studyHours = 10.0 + random.nextDouble() * 12.0,
                        midterm = 88.0 + random.nextDouble() * 11.0,
                        assignment = 90.0 + random.nextDouble() * 9.5,
                        gpa = 3.6 + random.nextDouble() * 0.4
                    )
                }
                archetype < 0.70 -> {
                    // Good / Average
                    Quint(
                        attendance = 80.0 + random.nextDouble() * 14.0,
                        studyHours = 5.0 + random.nextDouble() * 6.0,
                        midterm = 70.0 + random.nextDouble() * 17.0,
                        assignment = 72.0 + random.nextDouble() * 17.0,
                        gpa = 2.8 + random.nextDouble() * 0.8
                    )
                }
                archetype < 0.88 -> {
                    // Moderate Risk
                    Quint(
                        attendance = 68.0 + random.nextDouble() * 12.0,
                        studyHours = 2.5 + random.nextDouble() * 3.5,
                        midterm = 55.0 + random.nextDouble() * 14.0,
                        assignment = 58.0 + random.nextDouble() * 14.0,
                        gpa = 2.1 + random.nextDouble() * 0.7
                    )
                }
                else -> {
                    // High At-Risk
                    Quint(
                        attendance = 48.0 + random.nextDouble() * 20.0,
                        studyHours = 1.0 + random.nextDouble() * 2.5,
                        midterm = 38.0 + random.nextDouble() * 18.0,
                        assignment = 42.0 + random.nextDouble() * 18.0,
                        gpa = 1.3 + random.nextDouble() * 0.8
                    )
                }
            }

            // Subject specific variance
            val mathScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
            val scienceScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
            val englishScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
            val historyScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
            val quizScore = (baseAssign + (random.nextDouble() * 10 - 5)).coerceIn(20.0, 100.0)

            val student = StudentEntity(
                studentId = studentId,
                name = fullName,
                gradeLevel = classPair.first,
                section = classPair.second,
                attendancePct = (baseAttendance).coerceIn(30.0, 100.0).roundTo(1),
                studyHoursPerWeek = (baseStudyHrs).coerceIn(0.5, 30.0).roundTo(1),
                midtermScore = (baseMidterm).coerceIn(20.0, 100.0).roundTo(1),
                assignmentScore = (baseAssign).coerceIn(20.0, 100.0).roundTo(1),
                quizScore = quizScore.roundTo(1),
                mathScore = mathScore.roundTo(1),
                scienceScore = scienceScore.roundTo(1),
                englishScore = englishScore.roundTo(1),
                historyScore = historyScore.roundTo(1),
                extracurricularLevel = EXTRA_CURR[random.nextInt(EXTRA_CURR.size)],
                parentalEducation = PARENT_EDU[random.nextInt(PARENT_EDU.size)],
                socioEconomicStatus = SES[random.nextInt(SES.size)],
                internetAccess = random.nextDouble() > 0.12,
                previousTermGpa = (baseGpa).coerceIn(1.0, 4.0).roundTo(2),
                notes = if (baseAttendance < 70) "Flagged for frequent absences. Counselor follow-up recommended." else "",
                lastUpdated = System.currentTimeMillis() - (random.nextInt(30) * 86400000L)
            )
            list.add(student)
        }

        return list
    }

    fun generateSingleRandomStudent(
        profileType: String = "RANDOM",
        customId: String? = null
    ): StudentEntity {
        val random = Random.Default
        val firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.size)]
        val lastName = LAST_NAMES[random.nextInt(LAST_NAMES.size)]
        val fullName = "$firstName $lastName"
        val classPair = CLASSES[random.nextInt(CLASSES.size)]
        val studentId = customId ?: "STU-2024${(100..999).random()}"

        val (baseAttendance, baseStudyHrs, baseMidterm, baseAssign, baseGpa) = when (profileType.uppercase()) {
            "HIGH_ACHIEVER", "HIGH ACHIEVER", "EXCELLENT" -> {
                Quint(
                    attendance = 92.0 + random.nextDouble() * 7.5,
                    studyHours = 10.0 + random.nextDouble() * 10.0,
                    midterm = 88.0 + random.nextDouble() * 11.0,
                    assignment = 90.0 + random.nextDouble() * 9.0,
                    gpa = 3.6 + random.nextDouble() * 0.4
                )
            }
            "AVERAGE", "GOOD" -> {
                Quint(
                    attendance = 80.0 + random.nextDouble() * 14.0,
                    studyHours = 5.0 + random.nextDouble() * 5.0,
                    midterm = 70.0 + random.nextDouble() * 16.0,
                    assignment = 72.0 + random.nextDouble() * 16.0,
                    gpa = 2.8 + random.nextDouble() * 0.8
                )
            }
            "AT_RISK", "AT-RISK", "RISK" -> {
                Quint(
                    attendance = 48.0 + random.nextDouble() * 20.0,
                    studyHours = 1.0 + random.nextDouble() * 2.5,
                    midterm = 40.0 + random.nextDouble() * 18.0,
                    assignment = 44.0 + random.nextDouble() * 16.0,
                    gpa = 1.4 + random.nextDouble() * 0.8
                )
            }
            "ATTENDANCE_DEFICIT" -> {
                Quint(
                    attendance = 52.0 + random.nextDouble() * 12.0,
                    studyHours = 6.0 + random.nextDouble() * 4.0,
                    midterm = 82.0 + random.nextDouble() * 10.0,
                    assignment = 78.0 + random.nextDouble() * 12.0,
                    gpa = 3.0 + random.nextDouble() * 0.5
                )
            }
            else -> {
                val randChoice = random.nextDouble()
                when {
                    randChoice < 0.3 -> Quint(92.0 + random.nextDouble() * 7.0, 10.0 + random.nextDouble() * 8.0, 88.0 + random.nextDouble() * 10.0, 90.0 + random.nextDouble() * 9.0, 3.6 + random.nextDouble() * 0.4)
                    randChoice < 0.7 -> Quint(80.0 + random.nextDouble() * 14.0, 5.0 + random.nextDouble() * 5.0, 70.0 + random.nextDouble() * 16.0, 72.0 + random.nextDouble() * 16.0, 2.8 + random.nextDouble() * 0.8)
                    else -> Quint(50.0 + random.nextDouble() * 18.0, 1.5 + random.nextDouble() * 2.5, 42.0 + random.nextDouble() * 16.0, 45.0 + random.nextDouble() * 16.0, 1.5 + random.nextDouble() * 0.8)
                }
            }
        }

        val mathScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
        val scienceScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
        val englishScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
        val historyScore = (baseMidterm + (random.nextDouble() * 16 - 8)).coerceIn(20.0, 100.0)
        val quizScore = (baseAssign + (random.nextDouble() * 10 - 5)).coerceIn(20.0, 100.0)

        return StudentEntity(
            studentId = studentId,
            name = fullName,
            gradeLevel = classPair.first,
            section = classPair.second,
            attendancePct = baseAttendance.coerceIn(30.0, 100.0).roundTo(1),
            studyHoursPerWeek = baseStudyHrs.coerceIn(0.5, 30.0).roundTo(1),
            midtermScore = baseMidterm.coerceIn(20.0, 100.0).roundTo(1),
            assignmentScore = baseAssign.coerceIn(20.0, 100.0).roundTo(1),
            quizScore = quizScore.roundTo(1),
            mathScore = mathScore.roundTo(1),
            scienceScore = scienceScore.roundTo(1),
            englishScore = englishScore.roundTo(1),
            historyScore = historyScore.roundTo(1),
            extracurricularLevel = EXTRA_CURR[random.nextInt(EXTRA_CURR.size)],
            parentalEducation = PARENT_EDU[random.nextInt(PARENT_EDU.size)],
            socioEconomicStatus = SES[random.nextInt(SES.size)],
            internetAccess = random.nextDouble() > 0.10,
            previousTermGpa = baseGpa.coerceIn(1.0, 4.0).roundTo(2),
            notes = if (baseAttendance < 70) "Auto-generated profile with flagged attendance risk." else "",
            lastUpdated = System.currentTimeMillis()
        )
    }

    fun generateInitialInterventions(): List<InterventionEntity> {
        return listOf(
            InterventionEntity(
                studentId = "STU-2024185",
                studentName = "Elena Martinez",
                date = System.currentTimeMillis() - 86400000L * 3,
                actionType = "Attendance Mentoring",
                status = "In Progress",
                priority = "High",
                notes = "Daily morning check-in assigned with homeroom teacher. Parent notified.",
                assignedStaff = "Sarah Jenkins (Advisor)"
            ),
            InterventionEntity(
                studentId = "STU-2024192",
                studentName = "Tariq Al-Mansoor",
                date = System.currentTimeMillis() - 86400000L * 6,
                actionType = "Tutoring Program",
                status = "Planned",
                priority = "High",
                notes = "Enrolled in Math Remedial Lab on Tuesdays & Thursdays 3:30-4:30 PM.",
                assignedStaff = "Dr. Robert Vance"
            ),
            InterventionEntity(
                studentId = "STU-2024178",
                studentName = "Grace Jackson",
                date = System.currentTimeMillis() - 86400000L * 10,
                actionType = "Study Plan Restructure",
                status = "In Progress",
                priority = "Medium",
                notes = "Structured weekly study timetable prepared with 6h dedicated science/math blocks.",
                assignedStaff = "Maria Gomez (Counselor)"
            ),
            InterventionEntity(
                studentId = "STU-2024145",
                studentName = "Rafael Lopez",
                date = System.currentTimeMillis() - 86400000L * 14,
                actionType = "Parent Conference",
                status = "Completed",
                priority = "Medium",
                notes = "Parent agreed to monitor evening homework completion and limit non-academic screen time.",
                assignedStaff = "Sarah Jenkins (Advisor)"
            )
        )
    }

    private data class Quint(
        val attendance: Double,
        val studyHours: Double,
        val midterm: Double,
        val assignment: Double,
        val gpa: Double
    )

    private fun Double.roundTo(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return kotlin.math.round(this * multiplier) / multiplier
    }
}
