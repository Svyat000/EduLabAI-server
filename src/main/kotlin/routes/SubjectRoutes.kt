package routes

import app.appContainer
import mappers.toResponse
import modelsDTO.CreateEntityResponse
import modelsDTO.SubjectCreateRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.subjectRoutes() {

    authenticate("auth-jwt") {
        post("/subjects") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can create subjects"))
                return@post
            }

            try {
                val request = call.receive<SubjectCreateRequest>()
                val subjectId = appContainer.subjectService.createSubject(request.name, request.description, request.teacherId)
                call.respond(
                    HttpStatusCode.Created,
                    CreateEntityResponse("Subject created successfully", subjectId)
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to create subject: ${e.message}"))
            }
        }

        get("/subjects") {
            try {
                val subjects = appContainer.subjectService.getAllSubjects()
                val subjectResponses = subjects.map { it.toResponse() }
                call.respond(subjectResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to get subjects: ${e.message}"))
            }
        }

        get("/subjects/{id}") {
            try {
                val subjectId = call.parameters["id"]?.toIntOrNull()
                if (subjectId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid subject ID"))
                    return@get
                }

                val subject = appContainer.subjectService.getSubjectById(subjectId)
                call.respond(subject.toResponse())
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Subject not found: ${e.message}"))
            }
        }

        get("/my-subjects") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val teacherId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can view their subjects"))
                return@get
            }

            if (teacherId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Teacher ID not found"))
                return@get
            }

            try {
                val subjects = appContainer.subjectService.getSubjectsByTeacher(teacherId)
                val subjectResponses = subjects.map { it.toResponse() }
                call.respond(subjectResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to get subjects: ${e.message}"))
            }
        }

        put("/subjects/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can update subjects"))
                return@put
            }

            val subjectId = call.parameters["id"]?.toIntOrNull()
            if (subjectId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid subject ID"))
                return@put
            }

            try {
                val request = call.receive<SubjectCreateRequest>()
                val success = appContainer.subjectService.updateSubject(subjectId, request.name, request.description)

                if (success) {
                    call.respond(mapOf("message" to "Subject updated successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Subject not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to update subject: ${e.message}"))
            }
        }

        delete("/subjects/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can delete subjects"))
                return@delete
            }

            val subjectId = call.parameters["id"]?.toIntOrNull()
            if (subjectId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid subject ID"))
                return@delete
            }

            try {
                val success = appContainer.subjectService.deleteSubject(subjectId)
                if (success) {
                    call.respond(mapOf("message" to "Subject deleted successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Subject not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to delete subject: ${e.message}"))
            }
        }

        get("/subjects/{id}/assignments") {
            try {
                val subjectId = call.parameters["id"]?.toIntOrNull()
                if (subjectId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid subject ID"))
                    return@get
                }

                val assignments = appContainer.assignmentService.getAssignmentsBySubject(subjectId)
                val assignmentResponses = assignments.map { it.toResponse() }
                call.respond(assignmentResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Failed to get assignments: ${e.message}"))
            }
        }
    }
}