package info.ilham.tijarah.domain

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import java.io.Serializable

data class Website(val url: String)

data class FirecrawlRequest(
    val url: String,
    val formats: Set<String> = setOf("markdown", "summary"),
    val timeout: Int = 180_000
)

data class FirecrawlResponse(
    val success: Boolean,
    val data: Data
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class Data(
    val markdown: String? = null,
    val metadata: Metadata? = null,
    val summary: String? = null
) : Serializable

@JsonIgnoreProperties(ignoreUnknown = true)
data class Metadata(
    val description: String? = null,
    val title: String? = null,
    val keywords: String? = null,
    val author: String? = null
) : Serializable

enum class ScrapeStatus {
    REQUESTED,
    PROCESSING,
    PROCESSED
}
