package domain.repository

import domain.model.User

interface UserRepository {
    suspend fun createUser(email: String, passwordHash: String, role: String, firstName: String, lastName: String, groupId: Int?): User?
    suspend fun findUserByEmail(email: String): User?
    suspend fun findUserById(id: Int): User?
    suspend fun getAllUsers(): List<User>
    suspend fun getUsersByGroup(groupId: Int): List<User>
    suspend fun updateUserRole(userId: Int, newRole: String): Boolean
    suspend fun updateUser(userId: Int, email: String?, passwordHash: String?, firstName: String?, lastName: String?, groupId: Int?): Boolean
    suspend fun deleteUser(userId: Int): Boolean
}