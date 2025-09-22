package data.repository

import data.local.SubjectsTable
import domain.model.Subject
import domain.repository.SubjectRepository
import mappers.toSubject
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

class SubjectRepositoryImpl : SubjectRepository {

    private fun resultRowToSubject(row: ResultRow): Subject {
        return row.toSubject()
    }

    override suspend fun createSubject(name: String, description: String?, teacherId: Int): Int? {
        return transaction {
            SubjectsTable.insert {
                it[SubjectsTable.name] = name
                it[SubjectsTable.description] = description
                it[SubjectsTable.teacherId] = teacherId
            } get SubjectsTable.id
        }
    }

    override suspend fun getAllSubjects(): List<Subject> {
        return transaction {
            SubjectsTable.selectAll().map { resultRowToSubject(it) }
        }
    }

    override suspend fun getSubjectById(id: Int): Subject? {
        return transaction {
            SubjectsTable.selectAll().where { SubjectsTable.id eq id }
                .singleOrNull()?.let { resultRowToSubject(it) }
        }
    }

    override suspend fun getSubjectsByTeacher(teacherId: Int): List<Subject> {
        return transaction {
            SubjectsTable.selectAll().where { SubjectsTable.teacherId eq teacherId }
                .map { resultRowToSubject(it) }
        }
    }

    override suspend fun updateSubject(subjectId: Int, name: String?, description: String?): Boolean {
        return transaction {
            SubjectsTable.update({ SubjectsTable.id eq subjectId }) {
                name?.let { nameValue -> it[SubjectsTable.name] = nameValue }
                description?.let { descValue -> it[SubjectsTable.description] = descValue }
            } > 0
        }
    }

    override suspend fun deleteSubject(subjectId: Int): Boolean {
        return transaction {
            SubjectsTable.deleteWhere { SubjectsTable.id eq subjectId } > 0
        }
    }
}