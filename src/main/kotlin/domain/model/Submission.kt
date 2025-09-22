package domain.model

import java.time.LocalDateTime

data class Submission(
    val id: Int,
    val assignmentId: Int,
    val studentId: Int,
    val submittedCode: String,
    val aiAnalysis: String?,
    val teacherGrade: Int?,
    val submittedAt: LocalDateTime,
    val gradedAt: LocalDateTime?
)