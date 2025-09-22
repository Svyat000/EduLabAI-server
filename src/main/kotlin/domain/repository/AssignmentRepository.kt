package domain.repository

import domain.model.Assignment

interface AssignmentRepository {
    suspend fun createAssignment(title: String, description: String?, subjectId: Int, deadline: String?, createdBy: Int): Int?
    suspend fun getAllAssignments(): List<Assignment>
    suspend fun getAssignmentById(id: Int): Assignment?
    suspend fun getAssignmentsByTeacher(teacherId: Int): List<Assignment>
    suspend fun getAssignmentsBySubject(subjectId: Int): List<Assignment>
    suspend fun updateAssignment(assignmentId: Int, title: String?, description: String?, subjectId: Int?, deadline: String?): Boolean
    suspend fun deleteAssignment(assignmentId: Int): Boolean
}