package data.repository

import data.local.GroupsTable
import domain.model.Group
import domain.repository.GroupRepository
import mappers.toGroup
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update

class GroupRepositoryImpl : GroupRepository {

    private fun resultRowToGroup(row: ResultRow): Group {
        return row.toGroup()
    }

    override suspend fun createGroup(name: String, description: String?): Int? {
        return transaction {
            GroupsTable.insert {
                it[GroupsTable.name] = name
                it[GroupsTable.description] = description
            } get GroupsTable.id
        }
    }

    override suspend fun getAllGroups(): List<Group> {
        return transaction {
            GroupsTable.selectAll().map { resultRowToGroup(it) }
        }
    }

    override suspend fun getGroupById(id: Int): Group? {
        return transaction {
            GroupsTable.selectAll().where { GroupsTable.id eq id }
                .singleOrNull()?.let { resultRowToGroup(it) }
        }
    }

    override suspend fun updateGroup(groupId: Int, name: String?, description: String?): Boolean {
        return transaction {
            GroupsTable.update({ GroupsTable.id eq groupId }) {
                name?.let { nameValue -> it[GroupsTable.name] = nameValue }
                description?.let { descValue -> it[GroupsTable.description] = descValue }
            } > 0
        }
    }

    override suspend fun deleteGroup(groupId: Int): Boolean {
        return transaction {
            GroupsTable.deleteWhere { GroupsTable.id eq groupId } > 0
        }
    }
}