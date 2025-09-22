package domain.model

import java.time.LocalDateTime

data class Assignment(
    val id: Int,
    val title: String,
    val description: String,
    val subjectId: Int,
    val deadline: LocalDateTime?,
    val createdAt: LocalDateTime,
    val createdBy: Int
)