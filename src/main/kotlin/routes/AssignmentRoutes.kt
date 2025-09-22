package routes

import app.appContainer
import mappers.toResponse
import modelsDTO.AssignmentCreateRequest
import modelsDTO.CreateAssignmentResponse
import modelsDTO.DeleteResponse
import modelsDTO.UpdateAssignmentRequest
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.assignmentRoutes() {

    authenticate("auth-jwt") {
        post("/assignments") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val teacherId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can create assignments"))
                return@post
            }

            if (teacherId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Teacher ID not found"))
                return@post
            }

            try {
                val request = call.receive<AssignmentCreateRequest>()
                val assignmentId = appContainer.assignmentService.createAssignment(
                    request.title,
                    request.description,
                    request.subjectId,
                    request.deadline,
                    teacherId
                )
                call.respond(
                    HttpStatusCode.Created,
                    CreateAssignmentResponse("Assignment created successfully", assignmentId)
                )
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to create assignment: ${e.message}"))
            }
        }

        get("/assignments") {
            try {
                val assignments = appContainer.assignmentService.getAllAssignments()
                val assignmentResponses = assignments.map { it.toResponse() }
                call.respond(assignmentResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to get assignments: ${e.message}"))
            }
        }

        get("/assignments/{id}") {
            try {
                val assignmentId = call.parameters["id"]?.toIntOrNull()
                if (assignmentId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid assignment ID"))
                    return@get
                }

                val assignment = appContainer.assignmentService.getAssignmentById(assignmentId)
                call.respond(assignment.toResponse())
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Assignment not found: ${e.message}"))
            }
        }

        put("/assignments/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can update assignments"))
                return@put
            }

            val assignmentId = call.parameters["id"]?.toIntOrNull()
            if (assignmentId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid assignment ID"))
                return@put
            }

            try {
                val request = call.receive<UpdateAssignmentRequest>()
                val success = appContainer.assignmentService.updateAssignment(
                    assignmentId,
                    request.title,
                    request.description,
                    request.subjectId,
                    request.deadline
                )

                if (success) {
                    call.respond(mapOf("message" to "Assignment updated successfully"))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Assignment not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to update assignment: ${e.message}"))
            }
        }

        delete("/assignments/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can delete assignments"))
                return@delete
            }

            val assignmentId = call.parameters["id"]?.toIntOrNull()
            if (assignmentId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid assignment ID"))
                return@delete
            }

            try {
                val success = appContainer.assignmentService.deleteAssignment(assignmentId)
                if (success) {
                    call.respond(DeleteResponse("Assignment deleted successfully",true))
                } else {
                    call.respond(HttpStatusCode.NotFound, mapOf("error" to "Assignment not found"))
                }
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to delete assignment: ${e.message}"))
            }
        }

        get("/my-assignments") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val teacherId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can view their assignments"))
                return@get
            }

            if (teacherId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Teacher ID not found"))
                return@get
            }

            try {
                val assignments = appContainer.assignmentService.getAssignmentsByTeacher(teacherId)
                val assignmentResponses = assignments.map { it.toResponse() }
                call.respond(assignmentResponses)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("error" to "Failed to get assignments: ${e.message}"))
            }
        }
    }
}