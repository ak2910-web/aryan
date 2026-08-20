package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.StudentEntity
import com.example.ml.AcademicMlEngine
import com.example.ml.RiskLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("EduPredict", appName)
  }

  @Test
  fun `academic ml engine predicts high achiever correctly`() {
    val student = StudentEntity(
      studentId = "STU-TEST1",
      name = "High Performer",
      gradeLevel = "Grade 12",
      section = "A",
      attendancePct = 98.0,
      studyHoursPerWeek = 14.0,
      midtermScore = 95.0,
      assignmentScore = 94.0,
      quizScore = 96.0,
      mathScore = 98.0,
      scienceScore = 95.0,
      englishScore = 92.0,
      historyScore = 94.0,
      extracurricularLevel = "High",
      parentalEducation = "Master's/PhD",
      socioEconomicStatus = "High",
      internetAccess = true,
      previousTermGpa = 3.9
    )
    val prediction = AcademicMlEngine.predict(student)
    assertTrue(prediction.letterGrade.startsWith("A"))
    assertEquals(RiskLevel.EXCELLENT, prediction.riskLevel)
    assertTrue(prediction.predictedScore >= 90.0)
    assertTrue(prediction.shapFactors.isNotEmpty())
  }

  @Test
  fun `academic ml engine identifies at-risk student with explainability`() {
    val student = StudentEntity(
      studentId = "STU-TEST2",
      name = "At Risk Student",
      gradeLevel = "Grade 10",
      section = "B",
      attendancePct = 52.0,
      studyHoursPerWeek = 1.5,
      midtermScore = 45.0,
      assignmentScore = 48.0,
      quizScore = 40.0,
      mathScore = 42.0,
      scienceScore = 45.0,
      englishScore = 50.0,
      historyScore = 48.0,
      extracurricularLevel = "Low",
      parentalEducation = "High School",
      socioEconomicStatus = "Low",
      internetAccess = false,
      previousTermGpa = 1.6
    )
    val prediction = AcademicMlEngine.predict(student)
    assertEquals(RiskLevel.AT_RISK, prediction.riskLevel)
    assertTrue(prediction.predictedScore < 60.0)
    assertTrue(prediction.recommendations.isNotEmpty())
    assertTrue(prediction.recommendations.any { it.title.contains("Attendance", ignoreCase = true) || it.title.contains("Study", ignoreCase = true) })
  }

  @Test
  fun `academic ml engine generates explainability factors for attendance and study hours`() {
    val student = StudentEntity(
      studentId = "STU-EXP",
      name = "Explainability Test",
      gradeLevel = "Grade 11",
      section = "A",
      attendancePct = 95.0,
      studyHoursPerWeek = 2.0,
      midtermScore = 78.0,
      assignmentScore = 80.0,
      quizScore = 75.0,
      mathScore = 70.0,
      scienceScore = 75.0,
      englishScore = 80.0,
      historyScore = 78.0,
      extracurricularLevel = "Medium",
      parentalEducation = "Bachelor's",
      socioEconomicStatus = "Middle",
      internetAccess = true,
      previousTermGpa = 3.0
    )
    val prediction = AcademicMlEngine.predict(student)
    val factors = prediction.shapFactors
    assertTrue(factors.isNotEmpty())
    val attendanceFactor = factors.find { it.category.equals("Attendance", ignoreCase = true) }
    val studyFactor = factors.find { it.category.contains("Study", ignoreCase = true) }
    assertNotNull(attendanceFactor)
    assertNotNull(studyFactor)
    assertTrue(attendanceFactor!!.isPositive)
    assertTrue(!studyFactor!!.isPositive) // 2 hrs is below optimal -> negative drag
  }

  @Test
  fun `sample dataset generates valid random student profiles`() {
    val randomStudent = com.example.data.SampleDataset.generateSingleRandomStudent("RANDOM")
    assertTrue(randomStudent.name.isNotBlank())
    assertTrue(randomStudent.studentId.startsWith("STU-"))
    assertTrue(randomStudent.attendancePct in 30.0..100.0)
    assertTrue(randomStudent.studyHoursPerWeek in 0.5..35.0)

    val highAchiever = com.example.data.SampleDataset.generateSingleRandomStudent("HIGH_ACHIEVER")
    assertTrue(highAchiever.attendancePct >= 90.0)
    assertTrue(highAchiever.midtermScore >= 85.0)

    val atRisk = com.example.data.SampleDataset.generateSingleRandomStudent("AT_RISK")
    assertTrue(atRisk.attendancePct < 75.0)
    assertTrue(atRisk.midtermScore < 60.0)
  }

  @Test
  fun `login strictly requires unique student ID and rejects student names`() {
    val application = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = com.example.ui.MainViewModel(application)

    // Blank query should fail
    var success = viewModel.loginStudent("")
    org.junit.Assert.assertFalse(success)

    // Name-only query should fail because only unique ID is permitted
    success = viewModel.loginStudent("Alexander Patel")
    org.junit.Assert.assertFalse(success)

    // Non-existent ID query should fail
    success = viewModel.loginStudent("NON_EXISTENT_ID_9999")
    org.junit.Assert.assertFalse(success)
  }

  @Test
  fun `academic ML ensemble executes multi-model pipeline accurately`() {
    val sampleStudent = com.example.data.SampleDataset.generateInitialStudents(5).first()
    val report = com.example.ml.AcademicMlEnsemble.evaluateComprehensive(sampleStudent)

    // Grade score regression & confidence bounds
    assertTrue(report.gradeScore.predictedScore in 0.0..100.0)
    assertTrue(report.gradeScore.scoreRangeLow <= report.gradeScore.predictedScore)
    assertTrue(report.gradeScore.scoreRangeHigh >= report.gradeScore.predictedScore)
    assertTrue(report.gradeScore.confidencePct in 70.0..100.0)

    // Risk multi-class classification
    val sumProbs = report.riskClassification.probabilityAtRisk +
            report.riskClassification.probabilityAverage +
            report.riskClassification.probabilityGood +
            report.riskClassification.probabilityExcellent
    assertTrue(sumProbs in 0.90..1.10)

    // Dropout hazard Cox model
    assertTrue(report.dropoutHazard.hazardProbabilityPct in 0.0..100.0)
    assertTrue(report.dropoutHazard.primaryHazardDrivers.isNotEmpty())

    // Subject weak areas
    assertEquals(4, report.subjectWeakAreas.subjectDetails.size)
    assertTrue(report.subjectWeakAreas.primaryVulnerableSubject.isNotBlank())

    // 3-Month trajectory forecasting & velocity
    assertEquals(6, report.trajectory.timeSeriesPoints.size)
    assertTrue(report.trajectory.forecastMonth1 in 0.0..100.0)
    assertTrue(report.trajectory.forecastMonth2 in 0.0..100.0)
    assertTrue(report.trajectory.forecastMonth3 in 0.0..100.0)

    // Unsupervised clustering
    assertNotNull(report.cluster.archetype)
    assertTrue(report.cluster.cohortSizePct > 0.0)

    // NLP sentiment analysis
    val positiveSentiment = com.example.ml.AcademicMlEnsemble.analyzeNoteSentiment("Student demonstrated excellent leadership and improved greatly.")
    assertTrue(positiveSentiment.sentimentScore > 0)
    val stressedSentiment = com.example.ml.AcademicMlEnsemble.analyzeNoteSentiment("Severe exam anxiety and struggling with missed deadlines.")
    assertTrue(stressedSentiment.sentimentScore < 0)

    // Collaborative recommendations
    assertTrue(report.collaborativeRecommendations.recommendedInterventions.isNotEmpty())
    assertTrue(report.collaborativeRecommendations.recommendedResources.isNotEmpty())
  }
}
