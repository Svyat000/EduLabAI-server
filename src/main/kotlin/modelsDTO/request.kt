package modelsDTO

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val role: String,
    val firstName: String,
    val lastName: String,
    val groupId: Int? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class CodeRequest(
    val code: String
)

@Serializable
data class AssignmentCreateRequest(
    val title: String,
    val description: String? = null,
    val subjectId: Int,
    val deadline: String? = null
)

@Serializable
data class GradeSubmissionRequest(
    val grade: Int
)

@Serializable
data class UpdateUserRequest(
    val email: String? = null,
    val password: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val groupId: Int? = null
)

@Serializable
data class UpdateAssignmentRequest(
    val title: String? = null,
    val description: String? = null,
    val subjectId: Int? = null,
    val deadline: String? = null
)

@Serializable
data class GroupCreateRequest(
    val name: String,
    val description: String? = null
)

@Serializable
data class SubjectCreateRequest(
    val name: String,
    val description: String? = null,
    val teacherId: Int
)
