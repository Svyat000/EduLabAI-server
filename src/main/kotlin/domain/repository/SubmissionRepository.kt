package domain.repository

import domain.model.Submission

interface SubmissionRepository {
    suspend fun createSubmission(assignmentId: Int, studentId: Int, code: String): Int
    suspend fun updateSubmissionWithAnalysis(submissionId: Int, analysis: String)
    suspend fun gradeSubmission(submissionId: Int, grade: Int)
    suspend fun getSubmissionsByAssignment(assignmentId: Int): List<Submission>
    suspend fun getSubmissionsByStudent(studentId: Int): List<Submission>
    suspend fun getSubmissionById(submissionId: Int,studentId: Int?): Submission?
    suspend fun hasStudentSubmittedAssignment(studentId: Int, assignmentId: Int): Boolean
}