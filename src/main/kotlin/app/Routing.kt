package app

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import routes.assignmentRoutes
import routes.authRoutes
import routes.groupRoutes
import routes.profileRoutes
import routes.subjectRoutes
import routes.submissionRoutes
import routes.userRoutes

fun Application.configureRouting() {

    install(StatusPages) {
        exception<Throwable> { call, cause ->
            call.respondText(text = "500: ${cause.message}", status = HttpStatusCode.InternalServerError)
        }
        exception<IllegalArgumentException> { call, cause ->
            call.respondText(text = "400: ${cause.message}", status = HttpStatusCode.BadRequest)
        }
        exception<IllegalStateException> { call, cause ->
            call.respondText(text = "409: ${cause.message}", status = HttpStatusCode.Conflict)
        }
    }

    routing {
        get("/") {
            call.respondText("EduLabs AI Server is running!")
        }

        authRoutes()
        profileRoutes()
        userRoutes()
        assignmentRoutes()
        submissionRoutes()
        groupRoutes()
        subjectRoutes()
    }
}


