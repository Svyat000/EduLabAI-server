package mappers

import data.local.Assignments
import data.local.GroupsTable
import data.local.SubjectsTable
import data.local.UsersTable
import domain.model.Assignment
import domain.model.Group
import domain.model.Subject
import domain.model.Submission
import domain.model.User
import modelsDTO.AssignmentResponse
import modelsDTO.GroupResponse
import modelsDTO.SubjectResponse
import modelsDTO.SubmissionResponse
import modelsDTO.UserResponse
import org.jetbrains.exposed.sql.ResultRow

fun User.toResponse(): UserResponse {
    return UserResponse(
        id = this.id,
        email = this.email,
        firstName = this.firstName,
        lastName = this.lastName,
        role = this.role,
        groupId = this.groupId
    )
}

fun Assignment.toResponse(): AssignmentResponse {
    return AssignmentResponse(
        id = this.id,
        title = this.title,
        description = this.description,
        subjectId = this.subjectId,
        deadline = this.deadline?.toString(),
        createdAt = this.createdAt.toString(),
        createdBy = this.createdBy
    )
}

fun Group.toResponse(): GroupResponse {
    return GroupResponse(
        id = this.id,
        name = this.name,
        description = this.description,
        createdAt = this.createdAt.toString()
    )
}

fun Subject.toResponse(): SubjectResponse {
    return SubjectResponse(
        id = this.id,
        name = this.name,
        description = this.description,
        teacherId = this.teacherId,
        createdAt = this.createdAt.toString()
    )
}

fun Submission.toResponse(): SubmissionResponse {
    return SubmissionResponse(
        id = this.id,
        assignmentId = this.assignmentId,
        studentId = this.studentId,
        submittedCode = this.submittedCode,
        aiAnalysis = this.aiAnalysis,
        teacherGrade = this.teacherGrade,
        submittedAt = submittedAt.toString(),
        gradedAt = gradedAt.toString(),
    )
}

fun ResultRow.toUser(): User {
    return User(
        id = this[UsersTable.id],
        email = this[UsersTable.email],
        passwordHash = this[UsersTable.passwordHash],
        firstName = this[UsersTable.firstName],
        lastName = this[UsersTable.lastName],
        role = this[UsersTable.role],
        groupId = this[UsersTable.groupId]
    )
}

fun ResultRow.toGroup(): Group {
    return Group(
        id = this[GroupsTable.id],
        name = this[GroupsTable.name],
        description = this[GroupsTable.description],
        createdAt = this[GroupsTable.createdAt]
    )
}

fun ResultRow.toSubject(): Subject {
    return Subject(
        id = this[SubjectsTable.id],
        name = this[SubjectsTable.name],
        description = this[SubjectsTable.description],
        teacherId = this[SubjectsTable.teacherId],
        createdAt = this[SubjectsTable.createdAt]
    )
}

fun ResultRow.toAssignment(): Assignment {
    return Assignment(
        id = this[Assignments.id],
        title = this[Assignments.title],
        description = this[Assignments.description],
        subjectId = this[Assignments.subjectId],
        deadline = this[Assignments.deadline],
        createdAt = this[Assignments.createdAt],
        createdBy = this[Assignments.createdBy]
    )
}
