package routes

import app.appContainer
import mappers.toResponse
import modelsDTO.DeleteResponse
import modelsDTO.UpdateUserRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.userRoutes() {

    authenticate("auth-jwt") {
        get("/users") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can view users"))
                return@get
            }

            val users = appContainer.userService.getAllUsers()
            val userResponses = users.map { it.toResponse() }
            call.respond(userResponses)
        }

        get("/users/{id}") {
            val userId = call.parameters["id"]?.toIntOrNull()
            if (userId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
                return@get
            }
            try {
                val user = appContainer.userService.getUserById(userId)
                call.respond(user.toResponse())
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found: ${e.message}"))
            }
        }

        put("/users/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val requesterRole = principal?.getClaim("role", String::class)
            val requesterId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            val userId = call.parameters["id"]?.toIntOrNull()
            if (userId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
                return@put
            }

            if (requesterRole != "teacher" && requesterId != userId) {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Access denied"))
                return@put
            }

            try {
                val request = call.receive<UpdateUserRequest>()
                val success = appContainer.userService.updateUser(
                    userId,
                    request.email,
                    request.password,
                    request.firstName,
                    request.lastName,
                    request.groupId
                )

                if (success) {
                    call.respond(mapOf("message" to "User updated successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to update user: ${e.message}"))
            }
        }

        delete("/users/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can delete users"))
                return@delete
            }

            val userId = call.parameters["id"]?.toIntOrNull()
            if (userId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
                return@delete
            }

            try {
                val success = appContainer.userService.deleteUser(userId)
                if (success) {
                    call.respond(DeleteResponse("User deleted successfully", true))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to delete user: ${e.message}"))
            }
        }

        post("/users/{id}/update-role") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can update roles"))
                return@post
            }

            val userId = call.parameters["id"]?.toIntOrNull()
            if (userId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid user ID"))
                return@post
            }

            try {
                val request = call.receive<Map<String, String>>()
                val newRole = request["role"]
                if (newRole == null || (newRole != "student" && newRole != "teacher")) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Role must be 'student' or 'teacher'"))
                    return@post
                }

                val success = appContainer.userService.updateUserRole(userId, newRole)
                if (success) {
                    call.respond(mapOf("message" to "Role updated successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to update role: ${e.message}"))
            }
        }
    }
}