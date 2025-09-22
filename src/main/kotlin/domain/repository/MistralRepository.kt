package domain.repository

interface MistralRepository {
    suspend fun analyzeCode(code: String): String
}