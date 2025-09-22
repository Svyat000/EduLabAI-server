package domain.model

data class User(
    val id: Int,
    val email: String,
    val passwordHash: String,
    val firstName: String,
    val lastName: String,
    val role: String,
    val groupId: Int?
)