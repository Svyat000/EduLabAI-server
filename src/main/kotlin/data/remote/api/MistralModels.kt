package data.remote.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MistralMessage(
    @SerialName("role") val role: String,
    @SerialName("content") val content: String
)

@Serializable
data class MistralRequest(
    @SerialName("model") val model: String,
    @SerialName("messages") val messages: List<MistralMessage>,
    @SerialName("temperature") val temperature: Double,
    @SerialName("max_tokens") val maxTokens: Int
)

@Serializable
data class MistralChoice(
    @SerialName("index") val index: Int? = null,
    @SerialName("message") val message: MistralMessage? = null,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
data class MistralUsage(
    @SerialName("prompt_tokens") val promptTokens: Int? = null,
    @SerialName("completion_tokens") val completionTokens: Int? = null,
    @SerialName("total_tokens") val totalTokens: Int? = null
)

@Serializable
data class MistralResponse(
    @SerialName("id") val id: String? = null,
    @SerialName("object") val objectType: String? = null,
    @SerialName("created") val created: Long? = null,
    @SerialName("model") val model: String? = null,
    @SerialName("choices") val choices: List<MistralChoice>? = emptyList(),
    @SerialName("usage") val usage: MistralUsage? = null
)