package data.local

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.transactions.transaction

import java.time.LocalDateTime

object DatabaseConfig {
    fun init() {
        Database.connect(
            url = "jdbc:sqlite:users.db",
            driver = "org.sqlite.JDBC"
        )
        transaction {
            addLogger(StdOutSqlLogger)
            SchemaUtils.create(GroupsTable, UsersTable, SubjectsTable, Assignments, Submissions)
        }
    }
}

object GroupsTable : Table("groups") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 100)
    val description = text("description").nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
    override val primaryKey = PrimaryKey(id)
}

object UsersTable : Table("users") {
    val id = integer("id").autoIncrement()
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val firstName = varchar("first_name", 100)
    val lastName = varchar("last_name", 100)
    val role = varchar("role", 50)
    val groupId = integer("group_id").references(GroupsTable.id, onDelete = ReferenceOption.SET_NULL).nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
    override val primaryKey = PrimaryKey(id)
}

object Assignments : Table("assignments") {
    val id = integer("id").autoIncrement()
    val title = varchar("title", 200)
    val description = text("description")
    val subjectId = integer("subject_id").references(SubjectsTable.id, onDelete = ReferenceOption.CASCADE)
    val deadline = datetime("deadline").nullable()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
    val createdBy = integer("created_by").references(UsersTable.id)
    override val primaryKey = PrimaryKey(id)
}

object Submissions : Table("submissions") {
    val id = integer("id").autoIncrement()
    val assignmentId = integer("assignment_id").references(Assignments.id, onDelete = ReferenceOption.CASCADE)
    val studentId = integer("student_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val submittedCode = text("submitted_code")
    val aiAnalysis = text("ai_analysis").nullable()
    val teacherGrade = integer("teacher_grade").nullable()
    val submittedAt = datetime("submitted_at").clientDefault { LocalDateTime.now() }
    val gradedAt = datetime("graded_at").nullable()
    override val primaryKey = PrimaryKey(id)

    init {
        uniqueIndex("unique_assignment_student", assignmentId, studentId)
    }
}

object SubjectsTable : Table("subjects") {
    val id = integer("id").autoIncrement()
    val name = varchar("name", 200)
    val description = text("description").nullable()
    val teacherId = integer("teacher_id").references(UsersTable.id, onDelete = ReferenceOption.CASCADE)
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
    override val primaryKey = PrimaryKey(id)
}