package routes

import app.appContainer
import mappers.toResponse
import modelsDTO.CodeRequest
import modelsDTO.CodeResponse
import modelsDTO.GradeSubmissionRequest
import modelsDTO.SubmitCodeResponse
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.submissionRoutes() {

    authenticate("auth-jwt") {

        post("/check-code") {
            val principal = call.principal<JWTPrincipal>()
            val userRole = principal?.getClaim("role", String::class)

            if (userRole != "student") {
                call.respond(
                    HttpStatusCode.Forbidden,
                    mapOf("error" to "Access denied. Only students can submit code.")
                )
                return@post
            }

            try {
                val request = call.receive<CodeRequest>()
                val analysis = appContainer.submissionService.analyzeCodeStandalone(request.code)
                call.respond(CodeResponse(true, "Код проверен через Mistral", analysis))
            } catch (e: Exception) {
                call.respond(CodeResponse(false, "Ошибка: ${e.message}", null))
            }
        }

        post("/assignments/{id}/submit") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val studentId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (role != "student") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only students can submit assignments"))
                return@post
            }

            if (studentId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Student ID not found"))
                return@post
            }

            try {
                val assignmentId = call.parameters["id"]?.toIntOrNull()
                if (assignmentId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid assignment ID"))
                    return@post
                }

                val request = call.receive<CodeRequest>()
                val result = appContainer.submissionService.submitAssignment(assignmentId, studentId, request.code)

                val responseObj = SubmitCodeResponse(
                    valid = true,
                    message = "Code submitted and analyzed successfully",
                    submissionId = result.submissionId,
                    mistralAnalysis = result.mistralAnalysis
                )
                call.respond(responseObj)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to submit assignment: ${e.message}"))
            }
        }

        get("/assignments/{id}/submissions") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can view submissions"))
                return@get
            }

            try {
                val assignmentId = call.parameters["id"]?.toIntOrNull()
                if (assignmentId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid assignment ID"))
                    return@get
                }

                val submissions = appContainer.submissionService.getSubmissionsByAssignment(assignmentId)
                val submissionsResponse = submissions.map { it.toResponse() }
                call.respond(submissionsResponse)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to get submissions: ${e.message}")
                )
            }
        }

        post("/submissions/{id}/grade") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)

            if (role != "teacher") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only teachers can grade submissions"))
                return@post
            }

            try {
                val submissionId = call.parameters["id"]?.toIntOrNull()
                if (submissionId == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid submission ID"))
                    return@post
                }

                val request = call.receive<GradeSubmissionRequest>()
                appContainer.submissionService.gradeSubmission(submissionId, request.grade)
                call.respond(mapOf("message" to "Grade submitted successfully"))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Failed to grade submission: ${e.message}"))
            }
        }

        get("/my-submissions") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val studentId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            if (role != "student") {
                call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Only students can view their submissions"))
                return@get
            }

            if (studentId == null) {
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Student ID not found"))
                return@get
            }

            try {
                val submissions = appContainer.submissionService.getSubmissionsByStudent(studentId)
                val submissionsResponse = submissions.map { it.toResponse() }
                call.respond(submissionsResponse)
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    mapOf("error" to "Failed to get your submissions: ${e.message}")
                )
            }
        }

        get("/submissions/{id}") {
            val principal = call.principal<JWTPrincipal>()
            val role = principal?.getClaim("role", String::class)
            val userId = principal?.getClaim("userId", String::class)?.toIntOrNull()

            val submissionId = call.parameters["id"]?.toIntOrNull()
            if (submissionId == null) {
                call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid submission ID"))
                return@get
            }

            try {
                val submission = when (role) {
                    "teacher" -> {
                        appContainer.submissionService.getSubmissionById(submissionId, null)
                    }
                    "student" -> {
                        appContainer.submissionService.getSubmissionById(submissionId, studentId = userId)
                    }
                    else -> {
                        call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Invalid role"))
                        return@get
                    }
                }

                if (submission == null) {
                    call.respond(HttpStatusCode.Forbidden, mapOf("error" to "Access denied or submission not found"))
                    return@get
                }

                val submissionResponse = submission.toResponse()
                call.respond(submissionResponse)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound, mapOf("error" to "Submission not found: ${e.message}"))
            }
        }
    }
}