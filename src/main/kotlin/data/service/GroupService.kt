package data.service

import domain.model.Group
import domain.repository.GroupRepository

class GroupService(private val groupRepository: GroupRepository) {

    suspend fun createGroup(name: String, description: String?): Int {
        if (name.isBlank()) {
            throw IllegalArgumentException("Group name is required")
        }

        return groupRepository.createGroup(name, description)
            ?: throw Exception("Failed to create group")
    }

    suspend fun getAllGroups(): List<Group> {
        return groupRepository.getAllGroups()
    }

    suspend fun getGroupById(id: Int): Group {
        return groupRepository.getGroupById(id)
            ?: throw IllegalArgumentException("Group not found")
    }

    suspend fun updateGroup(groupId: Int, name: String?, description: String?): Boolean {
        if (name.isNullOrBlank() && description.isNullOrBlank()) {
            throw IllegalArgumentException("At least one field must be provided for update")
        }

        return groupRepository.updateGroup(groupId, name, description)
    }

    suspend fun deleteGroup(groupId: Int): Boolean {
        return groupRepository.deleteGroup(groupId)
    }
}