package domain.repository

import domain.model.Subject

interface SubjectRepository {
    suspend fun createSubject(name: String, description: String?, teacherId: Int): Int?
    suspend fun getAllSubjects(): List<Subject>
    suspend fun getSubjectById(id: Int): Subject?
    suspend fun getSubjectsByTeacher(teacherId: Int): List<Subject>
    suspend fun updateSubject(subjectId: Int, name: String?, description: String?): Boolean
    suspend fun deleteSubject(subjectId: Int): Boolean
}