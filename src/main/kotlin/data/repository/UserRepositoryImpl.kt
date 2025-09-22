package data.repository

import data.local.UsersTable
import domain.model.User
import domain.repository.UserRepository
import mappers.toUser
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.transaction

class UserRepositoryImpl : UserRepository {

    private fun resultRowToUser(row: ResultRow): User {
        return row.toUser()
    }

    override suspend fun createUser(email: String, passwordHash: String, role: String, firstName: String, lastName: String, groupId: Int?): User? {
        return transaction {
            val insertStatement = UsersTable.insert {
                it[UsersTable.email] = email
                it[UsersTable.passwordHash] = passwordHash
                it[UsersTable.role] = role
                it[UsersTable.firstName] = firstName
                it[UsersTable.lastName] = lastName
                it[UsersTable.groupId] = groupId
            }
            val insertedId = insertStatement[UsersTable.id]
            User(insertedId, email, passwordHash, firstName, lastName, role, groupId)
        }
    }

    override suspend fun findUserByEmail(email: String): User? {
        return transaction {
            UsersTable.selectAll().where { UsersTable.email eq email }
                .singleOrNull()?.let { resultRowToUser(it) }
        }
    }

    override suspend fun findUserById(id: Int): User? {
        return transaction {
            UsersTable.selectAll().where { UsersTable.id eq id }
                .singleOrNull()?.let { resultRowToUser(it) }
        }
    }

    override suspend fun getAllUsers(): List<User> {
        return transaction {
            UsersTable.selectAll().map { resultRowToUser(it) }
        }
    }

    override suspend fun getUsersByGroup(groupId: Int): List<User> {
        return transaction {
            UsersTable.selectAll().where { UsersTable.groupId eq groupId }
                .map { resultRowToUser(it) }
        }
    }

    override suspend fun updateUserRole(userId: Int, newRole: String): Boolean {
        return transaction {
            UsersTable.update({ UsersTable.id eq userId }) {
                it[role] = newRole
            } > 0
        }
    }

    override suspend fun updateUser(userId: Int, email: String?, passwordHash: String?, firstName: String?, lastName: String?, groupId: Int?): Boolean {
        return transaction {
            UsersTable.update({ UsersTable.id eq userId }) {
                email?.let { emailValue -> it[UsersTable.email] = emailValue }
                passwordHash?.let { hashValue -> it[UsersTable.passwordHash] = hashValue }
                firstName?.let { firstNameValue -> it[UsersTable.firstName] = firstNameValue }
                lastName?.let { lastNameValue -> it[UsersTable.lastName] = lastNameValue }
                groupId?.let { groupIdValue -> it[UsersTable.groupId] = groupIdValue }
            } > 0
        }
    }

    override suspend fun deleteUser(userId: Int): Boolean {
        return transaction {
            UsersTable.deleteWhere { UsersTable.id eq userId } > 0
        }
    }
}