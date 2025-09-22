package data.repository

import data.local.Submissions
import domain.model.Submission
import domain.repository.SubmissionRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.andWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime

class SubmissionRepositoryImpl : SubmissionRepository {

    private fun resultRowToSubmission(row: ResultRow): Submission {
        return Submission(
            id = row[Submissions.id],
            assignmentId = row[Submissions.assignmentId],
            studentId = row[Submissions.studentId],
            submittedCode = row[Submissions.submittedCode],
            aiAnalysis = row[Submissions.aiAnalysis],
            teacherGrade = row[Submissions.teacherGrade],
            submittedAt = row[Submissions.submittedAt],
            gradedAt = row[Submissions.gradedAt]
        )
    }

    override suspend fun createSubmission(assignmentId: Int, studentId: Int, code: String): Int {
        return transaction {
            Submissions.insert {
                it[Submissions.assignmentId] = assignmentId
                it[Submissions.studentId] = studentId
                it[Submissions.submittedCode] = code
            } get Submissions.id
        }
    }

    override suspend fun updateSubmissionWithAnalysis(submissionId: Int, analysis: String) {
        transaction {
            Submissions.update({ Submissions.id eq submissionId }) {
                it[Submissions.aiAnalysis] = analysis
            }
        }
    }

    override suspend fun gradeSubmission(submissionId: Int, grade: Int) {
        transaction {
            Submissions.update({ Submissions.id eq submissionId }) {
                it[Submissions.teacherGrade] = grade
                it[Submissions.gradedAt] = LocalDateTime.now()
            }
        }
    }

    override suspend fun getSubmissionsByAssignment(assignmentId: Int): List<Submission> {
        return transaction {
            Submissions.selectAll().where { Submissions.assignmentId eq assignmentId }
                .map { resultRowToSubmission(it) }
        }
    }

    override suspend fun getSubmissionsByStudent(studentId: Int): List<Submission> {
        return transaction {
            Submissions.selectAll().where { Submissions.studentId eq studentId }
                .map { resultRowToSubmission(it) }
        }
    }

    override suspend fun getSubmissionById(submissionId: Int, studentId: Int?): Submission? {
        return transaction {
            var query = Submissions.selectAll().where { Submissions.id eq submissionId }
            if (studentId != null) {
                query = query.andWhere { Submissions.studentId eq studentId }
            }
            query.singleOrNull()?.let { resultRowToSubmission(it) }
        }
    }

    override suspend fun hasStudentSubmittedAssignment(studentId: Int, assignmentId: Int): Boolean {
        return transaction {
            Submissions.selectAll().where {
                (Submissions.studentId eq studentId) and (Submissions.assignmentId eq assignmentId)
            }.count() > 0
        }
    }
}