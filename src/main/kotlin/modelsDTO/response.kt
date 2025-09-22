package modelsDTO

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse
)

@Serializable
data class CodeResponse(
    val valid: Boolean,
    val message: String,
    val mistralAnalysis: String? = null
)

@Serializable
data class CreateAssignmentResponse(
    val message: String,
    val assignmentId: Int
)

@Serializable
data class SubmitCodeResponse(
    val valid: Boolean,
    val message: String,
    val submissionId: Int?,
    val mistralAnalysis: String? = null
)

@Serializable
data class DeleteResponse(
    val message: String,
    val deleted: Boolean
)

@Serializable
data class UserResponse(
    val id: Int,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: String,
    val groupId: Int?
)

@Serializable
data class AssignmentResponse(
    val id: Int,
    val title: String,
    val description: String,
    val subjectId: Int,
    val deadline: String?,
    val createdAt: String,
    val createdBy: Int
)

@Serializable
data class SubmissionResponse(
    val id: Int,
    val assignmentId: Int,
    val studentId: Int,
    val submittedCode: String,
    val aiAnalysis: String?,
    val teacherGrade: Int?,
    val submittedAt: String,
    val gradedAt: String?
)

@Serializable
data class GroupResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val createdAt: String
)

@Serializable
data class SubjectResponse(
    val id: Int,
    val name: String,
    val description: String?,
    val teacherId: Int,
    val createdAt: String
)

@Serializable
data class CreateEntityResponse(
    val message: String,
    val id: Int
)