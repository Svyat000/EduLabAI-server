package data.service

import domain.model.User
import domain.repository.UserRepository
import domain.util.PasswordUtils

class UserService(private val userRepository: UserRepository) {

    suspend fun registerUser(email: String, password: String, role: String, firstName: String, lastName: String, groupId: Int?): Boolean {
        if (email.isBlank() || password.isBlank() || firstName.isBlank() || lastName.isBlank()) {
            throw IllegalArgumentException("Email, password, first name and last name are required")
        }

        if (!email.contains("@") || !email.contains(".")) {
            throw IllegalArgumentException("Invalid email format")
        }

        if (password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters long")
        }

        if (role !in listOf("student", "teacher")) {
            throw IllegalArgumentException("Role must be 'student' or 'teacher'")
        }

        if (role == "student" && groupId == null) {
            throw IllegalArgumentException("Group is required for students")
        }

        if (role == "teacher" && groupId != null) {
            throw IllegalArgumentException("Teachers cannot be assigned to groups")
        }

        if (userRepository.findUserByEmail(email) != null) {
            throw IllegalStateException("User with this email already exists")
        }

        val passwordHash = PasswordUtils.hashPassword(password)
        val newUser = userRepository.createUser(email, passwordHash, role, firstName, lastName, groupId)

        return newUser != null
    }

    suspend fun authenticateUser(email: String, password: String): User? {
        val user = userRepository.findUserByEmail(email) ?: return null
        if (!PasswordUtils.verifyPassword(password, user.passwordHash)) {
            return null
        }
        return user
    }

    suspend fun getAllUsers(): List<User> {
        return userRepository.getAllUsers()
    }

    suspend fun getUsersByGroup(groupId: Int): List<User> {
        return userRepository.getUsersByGroup(groupId)
    }

    suspend fun updateUserRole(userId: Int, newRole: String): Boolean {
        if (newRole !in listOf("student", "teacher")) {
            throw IllegalArgumentException("Role must be 'student' or 'teacher'")
        }
        return userRepository.updateUserRole(userId, newRole)
    }

    suspend fun getUserById(userId: Int): User {
        return userRepository.findUserById(userId)
            ?: throw IllegalArgumentException("User not found")
    }

    suspend fun updateUser(userId: Int, email: String?, password: String?, firstName: String?, lastName: String?, groupId: Int?): Boolean {

        if (!email.isNullOrBlank()) {
            val existingUser = userRepository.findUserByEmail(email)
            if (existingUser != null && existingUser.id != userId) {
                throw IllegalStateException("Email is already taken")
            }
        }

        val passwordHash = password?.let { PasswordUtils.hashPassword(it) }
        return userRepository.updateUser(userId, email, passwordHash, firstName, lastName, groupId)
    }

    suspend fun deleteUser(userId: Int): Boolean {
        return userRepository.deleteUser(userId)
    }

    suspend fun getUserByEmail(email: String) : User?{
        return userRepository.findUserByEmail(email)
    }
}