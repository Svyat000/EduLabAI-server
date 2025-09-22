package routes

import app.appContainer
import mappers.toResponse
import modelsDTO.CreateEntityResponse
import modelsDTO.GroupCreateRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.groupRoutes() {

    authenticate("auth-jwt") {
        post("/groups") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can create groups"))
                return@post
            }

            try {
                val request = call.receive<GroupCreateRequest>()
                val groupId = appContainer.groupService.createGroup(request.name, request.description)
                call.respond(
                    HttpStatusCode.Created,
                    CreateEntityResponse("Group created successfully", groupId)
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to create group: ${e.message}"))
            }
        }

        get("/groups") {
            try {
                val groups = appContainer.groupService.getAllGroups()
                val groupResponses = groups.map { it.toResponse() }
                call.respond(groupResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to get groups: ${e.message}"))
            }
        }

        get("/groups/{id}") {
            try {
                val groupId = call.parameters["id"]?.toIntOrNull()
                if (groupId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid group ID"))
                    return@get
                }

                val group = appContainer.groupService.getGroupById(groupId)
                call.respond(group.toResponse())
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Group not found: ${e.message}"))
            }
        }

        put("/groups/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can update groups"))
                return@put
            }

            val groupId = call.parameters["id"]?.toIntOrNull()
            if (groupId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid group ID"))
                return@put
            }

            try {
                val request = call.receive<GroupCreateRequest>()
                val success = appContainer.groupService.updateGroup(groupId, request.name, request.description)

                if (success) {
                    call.respond(mapOf("message" to "Group updated successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Group not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to update group: ${e.message}"))
            }
        }

        delete("/groups/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can delete groups"))
                return@delete
            }

            val groupId = call.parameters["id"]?.toIntOrNull()
            if (groupId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid group ID"))
                return@delete
            }

            try {
                val success = appContainer.groupService.deleteGroup(groupId)
                if (success) {
                    call.respond(mapOf("message" to "Group deleted successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Group not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to delete group: ${e.message}"))
            }
        }

        get("/groups/{id}/students") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can view group students"))
                return@get
            }

            val groupId = call.parameters["id"]?.toIntOrNull()
            if (groupId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid group ID"))
                return@get
            }

            try {
                val students = appContainer.userService.getUsersByGroup(groupId)
                val studentResponses = students.map { it.toResponse() }
                call.respond(studentResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Failed to get students: ${e.message}"))
            }
        }
    }
}