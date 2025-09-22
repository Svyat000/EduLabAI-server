package data.service

import domain.model.Assignment
import domain.repository.AssignmentRepository

class AssignmentService(private val assignmentRepository: AssignmentRepository) {

    suspend fun createAssignment(title: String, description: String?, subjectId: Int, deadline: String?, createdBy: Int): Int {
        if (title.isBlank()) {
            throw IllegalArgumentException("Title is required")
        }

        return assignmentRepository.createAssignment(title, description, subjectId, deadline, createdBy)
            ?: throw Exception("Failed to create assignment")
    }

    suspend fun getAllAssignments(): List<Assignment> {
        return assignmentRepository.getAllAssignments()
    }

    suspend fun getAssignmentById(id: Int): Assignment {
        return assignmentRepository.getAssignmentById(id)
            ?: throw IllegalArgumentException("Assignment not found")
    }

    suspend fun getAssignmentsBySubject(subjectId: Int): List<Assignment> {
        return assignmentRepository.getAssignmentsBySubject(subjectId)
    }

    suspend fun updateAssignment(assignmentId: Int, title: String?, description: String?, subjectId: Int?, deadline: String?): Boolean {
        val assignment = assignmentRepository.getAssignmentById(assignmentId)
            ?: throw IllegalArgumentException("Assignment not found")

        return assignmentRepository.updateAssignment(
            assignmentId,
            title ?: assignment.title,
            description ?: assignment.description,
            subjectId ?: assignment.subjectId,
            deadline
        )
    }

    suspend fun deleteAssignment(assignmentId: Int): Boolean {
        return assignmentRepository.deleteAssignment(assignmentId)
    }

    suspend fun getAssignmentsByTeacher(teacherId: Int): List<Assignment> {
        return assignmentRepository.getAssignmentsByTeacher(teacherId)
    }
}