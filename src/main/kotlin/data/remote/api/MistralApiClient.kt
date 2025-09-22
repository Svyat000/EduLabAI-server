package data.remote.api

import domain.repository.MistralRepository
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import org.slf4j.LoggerFactory

class MistralApiClient(
    private val client: HttpClient,
    private val apiKey: String
) : MistralRepository {

    private val logger = LoggerFactory.getLogger(MistralApiClient::class.java)

    override suspend fun analyzeCode(code: String): String {
        val analysisPrompt = """
            Проанализируй следующий программный код на ошибки, стиль, эффективность и предложи улучшения:
            Отвечай на русском языке. Покажи в процентном соотношении от 0 до 100% на сколько много ошибок в этом коде
            Так же поставь свою оценку от 0 до 100 баллов.
            $code
        """.trimIndent()

        val mistralReq = MistralRequest(
            model = "mistral-small",
            messages = listOf(MistralMessage(role = "user", content = analysisPrompt)),
            temperature = 0.7,
            maxTokens = 2000
        )

        try {
            logger.info("Sending request to Mistral API for code analysis")

            val response: HttpResponse = client.post("https://api.mistral.ai/v1/chat/completions") {
                header("Authorization", "Bearer $apiKey")
                contentType(ContentType.Application.Json)
                setBody(mistralReq)
            }

            logger.info("Mistral API response status: ${response.status}")

            if (response.status != HttpStatusCode.OK) {
                val errorBody = response.bodyAsText()
                logger.error("Mistral API error: ${response.status}, body: $errorBody")
                throw Exception("Mistral API error: ${response.status}")
            }

            val mistralResponse: MistralResponse = response.body()
            val analysis = mistralResponse.choices?.firstOrNull()?.message?.content
                ?: "Не удалось получить анализ. Ответ API не содержит content."

            logger.info("Successfully received analysis from Mistral API")
            return analysis

        } catch (e: Exception) {
            logger.error("Error calling Mistral API: ${e.message}", e)
            throw Exception("Ошибка при обращении к Mistral API: ${e.message}")
        }
    }
}