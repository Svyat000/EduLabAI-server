package domain.repository

import domain.model.Group

interface GroupRepository {
    suspend fun createGroup(name: String, description: String?): Int?
    suspend fun getAllGroups(): List<Group>
    suspend fun getGroupById(id: Int): Group?
    suspend fun updateGroup(groupId: Int, name: String?, description: String?): Boolean
    suspend fun deleteGroup(groupId: Int): Boolean
}