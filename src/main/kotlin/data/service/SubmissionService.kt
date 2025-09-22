package data.service

import domain.model.Submission
import domain.model.SubmissionAnalysisResult
import domain.repository.MistralRepository
import domain.repository.SubmissionRepository

class SubmissionService(
    private val submissionRepository: SubmissionRepository,
    private val mistralRepository: MistralRepository
) {

    suspend fun submitAssignment(assignmentId: Int, studentId: Int, code: String): SubmissionAnalysisResult {
        if (code.isBlank()) {
            throw IllegalArgumentException("Code cannot be empty")
        }
        if (submissionRepository.hasStudentSubmittedAssignment(studentId, assignmentId)) {
            throw IllegalStateException("You have already submitted this assignment")
        }

        val submissionId = submissionRepository.createSubmission(assignmentId, studentId, code)
        val analysis = mistralRepository.analyzeCode(code)
        submissionRepository.updateSubmissionWithAnalysis(submissionId, analysis)

        return SubmissionAnalysisResult(submissionId, analysis)
    }

    suspend fun getSubmissionsByAssignment(assignmentId: Int): List<Submission> {
        return submissionRepository.getSubmissionsByAssignment(assignmentId)
    }

    suspend fun getSubmissionsByStudent(studentId: Int): List<Submission> {
        return submissionRepository.getSubmissionsByStudent(studentId)
    }

    suspend fun gradeSubmission(submissionId: Int, grade: Int) {
        if (grade !in 1..100) {
            throw IllegalArgumentException("Grade must be between 1 and 100")
        }
        submissionRepository.gradeSubmission(submissionId, grade)
    }

    suspend fun analyzeCodeStandalone(code: String): String {
        if (code.isBlank()) {
            throw IllegalArgumentException("Code cannot be empty")
        }
        return mistralRepository.analyzeCode(code)
    }

    suspend fun getSubmissionById(submissionId: Int, studentId: Int?): Submission {
        return submissionRepository.getSubmissionById(submissionId, studentId)
            ?: throw IllegalArgumentException("Submission not found")
    }
}