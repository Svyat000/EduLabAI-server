package routes

import app.appContainer
import mappers.toResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.profileRoutes() {

    authenticate("auth-jwt") {

        get("/profile") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (userId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "User ID not found"))
                return@get
            }

            try {
                val user = appContainer.userService.getUserById(userId)
                call.respond(user.toResponse())
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "User not found: ${e.message}"))
            }
        }

        get("/profile/old") {
            val principal = call.principal<JWTPrincipal>()
            val userId = principal?.getClaim("userId", String::class)
            val email = principal?.getClaim("email", String::class)
            val firstName = principal?.getClaim("firstName", String::class)
            val lastName = principal?.getClaim("lastName", String::class)
            val role = principal?.getClaim("role", String::class)
            val groupId = principal?.getClaim("groupId", String::class)

            call.respond(
                mapOf(
                    "userId" to userId,
                    "email" to email,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "role" to role,
                    "groupId" to groupId,
                    "message" to "This is protected data!"
                )
            )
        }
    }
}
