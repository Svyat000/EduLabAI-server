package app

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import kotlinx.coroutines.runBlocking
import org.slf4j.LoggerFactory

object JwtConfig {
    lateinit var audience: String
    lateinit var issuer: String
    lateinit var secret: String
}

private val logger = LoggerFactory.getLogger("JwtValidation")

fun Application.configureSecurity() {
    val jwtAudience = environment.config.property("ktor.jwt.audience").getString()
    val jwtIssuer = environment.config.property("ktor.jwt.issuer").getString()
    val jwtRealm = environment.config.property("ktor.jwt.realm").getString()



    val jwtSecret = System.getenv("JWT_SECRET") ?: run {
        val fromConfig = environment.config.propertyOrNull("ktor.jwt.secret")?.getString()
        if (fromConfig != null && !fromConfig.startsWith("$")) fromConfig else null
    }

    if (jwtSecret.isNullOrBlank()) {
        throw IllegalStateException("JWT_SECRET environment variable is not set and no valid fallback in config")
    }

    JwtConfig.audience = jwtAudience
    JwtConfig.issuer = jwtIssuer
    JwtConfig.secret = jwtSecret

    authentication {
        jwt("auth-jwt") {
            realm = jwtRealm
            verifier(
                JWT
                    .require(Algorithm.HMAC256(jwtSecret))
                    .withAudience(jwtAudience)
                    .withIssuer(jwtIssuer)
                    .build()
            )
            validate { credential ->
                if (credential.payload.audience.contains(jwtAudience)) {
                    val userIdString = credential.payload.getClaim("userId").asString()
                    val userId = userIdString?.toIntOrNull()
                    val userRole = credential.payload.getClaim("role").asString()

                    if (userId != null && userRole != null) {
                        val userExists = runBlocking {
                            try {
                                appContainer.userRepository.findUserById(userId) != null
                            } catch (e: Exception) {
                                logger.error("Error validating JWT user: ${e.message}", e)
                                false
                            }
                        }
                        if (userExists) {
                            JWTPrincipal(credential.payload)
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                } else {
                    null
                }
            }
        }
    }
}