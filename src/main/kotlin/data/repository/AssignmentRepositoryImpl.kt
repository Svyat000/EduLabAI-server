package data.repository

import data.local.Assignments
import domain.model.Assignment
import domain.repository.AssignmentRepository
import mappers.toAssignment
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime

class AssignmentRepositoryImpl : AssignmentRepository {

    private fun resultRowToAssignment(row: ResultRow): Assignment {
        return row.toAssignment()
    }

    override suspend fun createAssignment(
        title: String,
        description: String?,
        subjectId: Int,
        deadline: String?,
        createdBy: Int
    ): Int? {
        val parsedDeadline: LocalDateTime? = deadline?.let { LocalDateTime.parse(it) }

        return transaction {
            Assignments.insert {
                it[Assignments.title] = title
                it[Assignments.description] = description ?: ""
                it[Assignments.subjectId] = subjectId
                it[Assignments.deadline] = parsedDeadline
                it[Assignments.createdAt] = LocalDateTime.now()
                it[Assignments.createdBy] = createdBy
            } get Assignments.id
        }
    }

    override suspend fun getAllAssignments(): List<Assignment> {
        return transaction {
            Assignments.selectAll().map { resultRowToAssignment(it) }
        }
    }

    override suspend fun getAssignmentById(id: Int): Assignment? {
        return transaction {
            Assignments.selectAll().where { Assignments.id eq id }
                .singleOrNull()?.let { resultRowToAssignment(it) }
        }
    }

    override suspend fun getAssignmentsByTeacher(teacherId: Int): List<Assignment> {
        return transaction {
            Assignments.selectAll().where { Assignments.createdBy eq teacherId }
                .map { resultRowToAssignment(it) }
        }
    }

    override suspend fun getAssignmentsBySubject(subjectId: Int): List<Assignment> {
        return transaction {
            Assignments.selectAll().where { Assignments.subjectId eq subjectId }
                .map { resultRowToAssignment(it) }
        }
    }

    override suspend fun updateAssignment(
        assignmentId: Int,
        title: String?,
        description: String?,
        subjectId: Int?,
        deadline: String?
    ): Boolean {
        val parsedDeadline: LocalDateTime? = deadline?.let { LocalDateTime.parse(it) }

        return transaction {
            Assignments.update({ Assignments.id eq assignmentId }) {
                title?.let { titleValue -> it[Assignments.title] = titleValue }
                description?.let { descValue -> it[Assignments.description] = descValue }
                subjectId?.let { subjectIdValue -> it[Assignments.subjectId] = subjectIdValue }
                parsedDeadline?.let { deadlineValue -> it[Assignments.deadline] = deadlineValue }
            } > 0
        }
    }

    override suspend fun deleteAssignment(assignmentId: Int): Boolean {
        return transaction {
            Assignments.deleteWhere { Assignments.id eq assignmentId } > 0
        }
    }
}