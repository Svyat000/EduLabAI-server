package routes

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import app.JwtConfig
import app.appContainer
import mappers.toResponse
import modelsDTO.AuthResponse
import modelsDTO.LoginRequest
import modelsDTO.RegisterRequest
import io.ktor.http.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.util.*

fun Route.authRoutes() {

    post("/auth/register") {
        try {
            val registerRequest = call.receive<RegisterRequest>()
            val success = appContainer.userService.registerUser(
                registerRequest.email,
                registerRequest.password,
                registerRequest.role,
                registerRequest.firstName,
                registerRequest.lastName,
                registerRequest.groupId
            )

            if (success) {
                val user = appContainer.userService.authenticateUser(
                    registerRequest.email,
                    registerRequest.password
                )

                if (user != null) {
                    val token = JWT.create()
                        .withAudience(JwtConfig.audience)
                        .withIssuer(JwtConfig.issuer)
                        .withClaim("userId", user.id.toString())
                        .withClaim("email", user.email)
                        .withClaim("firstName", user.firstName)
                        .withClaim("lastName", user.lastName)
                        .withClaim("role", user.role)
                        .withClaim("groupId", user.groupId?.toString())
                        .withExpiresAt(Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000))
                        .sign(Algorithm.HMAC256(JwtConfig.secret))

                    call.respond(HttpStatusCode.Created, AuthResponse(token, user.toResponse()))
                } else {
                    call.respond(HttpStatusCode.Created, mapOf("message" to "User registered successfully"))
                }
            } else {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Registration failed"))
            }
        } catch (e: Exception) {
            call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Registration failed: ${e.message}"))
        }
    }

    post("/auth/login") {
        try {
            val loginRequest = call.receive<LoginRequest>()
            val user = appContainer.userService.authenticateUser(loginRequest.email, loginRequest.password)
                ?: throw IllegalArgumentException("Invalid email or password")

            val token = JWT.create()
                .withAudience(JwtConfig.audience)
                .withIssuer(JwtConfig.issuer)
                .withClaim("userId", user.id.toString())
                .withClaim("email", user.email)
                .withClaim("firstName", user.firstName)
                .withClaim("lastName", user.lastName)
                .withClaim("role", user.role)
                .withClaim("groupId", user.groupId?.toString())
                .withExpiresAt(Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000))
                .sign(Algorithm.HMAC256(JwtConfig.secret))

            call.respond(AuthResponse(token, user.toResponse()))
        } catch (e: Exception) {
            call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Login failed: ${e.message}"))
        }
    }
}