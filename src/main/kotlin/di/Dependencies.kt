package di

import data.remote.api.MistralApiClient
import data.repository.AssignmentRepositoryImpl
import data.repository.GroupRepositoryImpl
import data.repository.SubjectRepositoryImpl
import data.repository.SubmissionRepositoryImpl
import data.repository.UserRepositoryImpl
import domain.repository.AssignmentRepository
import domain.repository.MistralRepository
import domain.repository.SubmissionRepository
import domain.repository.UserRepository
import data.service.AssignmentService
import data.service.GroupService
import data.service.SubjectService
import data.service.SubmissionService
import data.service.UserService
import domain.repository.GroupRepository
import domain.repository.SubjectRepository
import io.ktor.client.*
import io.ktor.client.engine.apache.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class AppContainer {

    val httpClient: HttpClient by lazy {
        HttpClient(Apache) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true })
            }
        }
    }

    val userRepository: UserRepository by lazy { UserRepositoryImpl() }
    val assignmentRepository: AssignmentRepository by lazy { AssignmentRepositoryImpl() }
    val submissionRepository: SubmissionRepository by lazy { SubmissionRepositoryImpl() }
    val groupRepository: GroupRepository by lazy { GroupRepositoryImpl() }
    val subjectRepository: SubjectRepository by lazy { SubjectRepositoryImpl() }

    val mistralRepository: MistralRepository by lazy {
        val apiKey = getMistralApiKey()
        MistralApiClient(httpClient, apiKey)
    }

    val userService: UserService by lazy { UserService(userRepository) }
    val assignmentService: AssignmentService by lazy { AssignmentService(assignmentRepository) }
    val submissionService: SubmissionService by lazy {
        SubmissionService(submissionRepository, mistralRepository)
    }
    val groupService: GroupService by lazy { GroupService(groupRepository) }
    val subjectService: SubjectService by lazy { SubjectService(subjectRepository, userRepository) }

    private fun getMistralApiKey(): String {
        return System.getenv("MISTRAL_API_KEY") ?: run {
            throw IllegalStateException("MISTRAL_API_KEY environment variable is not set")
        }
    }

    fun dispose() {
        httpClient.close()
    }
}