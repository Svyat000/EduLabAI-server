package data.service

import domain.model.Subject
import domain.repository.SubjectRepository
import domain.repository.UserRepository

class SubjectService(
    private val subjectRepository: SubjectRepository,
    private val userRepository: UserRepository
) {

    suspend fun createSubject(name: String, description: String?, teacherId: Int): Int {
        if (name.isBlank()) {
            throw IllegalArgumentException("Subject name is required")
        }

        val teacher = userRepository.findUserById(teacherId)
            ?: throw IllegalArgumentException("Teacher not found")

        if (teacher.role != "teacher") {
            throw IllegalArgumentException("User is not a teacher")
        }

        return subjectRepository.createSubject(name, description, teacherId)
            ?: throw Exception("Failed to create subject")
    }

    suspend fun getAllSubjects(): List<Subject> {
        return subjectRepository.getAllSubjects()
    }

    suspend fun getSubjectById(id: Int): Subject {
        return subjectRepository.getSubjectById(id)
            ?: throw IllegalArgumentException("Subject not found")
    }

    suspend fun getSubjectsByTeacher(teacherId: Int): List<Subject> {
        return subjectRepository.getSubjectsByTeacher(teacherId)
    }

    suspend fun updateSubject(subjectId: Int, name: String?, description: String?): Boolean {
        if (name.isNullOrBlank() && description.isNullOrBlank()) {
            throw IllegalArgumentException("At least one field must be provided for update")
        }

        return subjectRepository.updateSubject(subjectId, name, description)
    }

    suspend fun deleteSubject(subjectId: Int): Boolean {
        return subjectRepository.deleteSubject(subjectId)
    }
}