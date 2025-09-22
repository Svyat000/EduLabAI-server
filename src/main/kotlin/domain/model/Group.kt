package domain.model

import java.time.LocalDateTime

data class Group(
    val id: Int,
    val name: String,
    val description: String?,
    val createdAt: LocalDateTime
)