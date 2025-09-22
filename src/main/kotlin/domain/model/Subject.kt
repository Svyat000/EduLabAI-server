package domain.model

import java.time.LocalDateTime

data class Subject(
    val id: Int,
    val name: String,
    val description: String?,
    val teacherId: Int,
    val createdAt: LocalDateTime
)