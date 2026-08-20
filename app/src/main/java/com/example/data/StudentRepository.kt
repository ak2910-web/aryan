package com.example.data

import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {

    val allStudents: Flow<List<StudentEntity>> = studentDao.getAllStudents()
    val allInterventions: Flow<List<InterventionEntity>> = studentDao.getAllInterventions()

    fun getStudentById(id: Long): Flow<StudentEntity?> = studentDao.getStudentById(id)
    fun getStudentByStudentId(studentId: String): Flow<StudentEntity?> = studentDao.getStudentByStudentId(studentId)
    fun getInterventionsForStudent(studentId: String): Flow<List<InterventionEntity>> =
        studentDao.getInterventionsForStudent(studentId)

    suspend fun insertStudent(student: StudentEntity): Long = studentDao.insertStudent(student)
    suspend fun insertAll(students: List<StudentEntity>) = studentDao.insertAll(students)
    suspend fun updateStudent(student: StudentEntity) = studentDao.updateStudent(student)
    suspend fun deleteStudent(student: StudentEntity) = studentDao.deleteStudent(student)
    suspend fun deleteStudentById(id: Long) = studentDao.deleteStudentById(id)
    suspend fun deleteAllStudents() = studentDao.deleteAllStudents()

    suspend fun resetToSampleData(count: Int = 200) {
        studentDao.deleteAllStudents()
        val sampleStudents = SampleDataset.generateInitialStudents(count)
        studentDao.insertAll(sampleStudents)
        val initialInterventions = SampleDataset.generateInitialInterventions()
        for (intervention in initialInterventions) {
            studentDao.insertIntervention(intervention)
        }
    }

    suspend fun insertIntervention(intervention: InterventionEntity): Long =
        studentDao.insertIntervention(intervention)
    suspend fun updateIntervention(intervention: InterventionEntity) =
        studentDao.updateIntervention(intervention)
    suspend fun deleteIntervention(intervention: InterventionEntity) =
        studentDao.deleteIntervention(intervention)
    suspend fun deleteInterventionById(id: Long) =
        studentDao.deleteInterventionById(id)
}
