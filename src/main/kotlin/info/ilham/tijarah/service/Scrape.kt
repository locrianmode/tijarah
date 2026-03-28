package info.ilham.tijarah.service

import info.ilham.tijarah.domain.Business
import info.ilham.tijarah.domain.BusinessRepository
import info.ilham.tijarah.domain.FirecrawlRequest
import info.ilham.tijarah.domain.FirecrawlResponse
import info.ilham.tijarah.domain.ScrapeStatus
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.springframework.http.MediaType
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody

private val logger = KotlinLogging.logger {}

@Component
class Scraper(val scrapeService: ScrapeService) {

    @Scheduled(fixedRate = 10_000)
    fun schedule() = runBlocking {
        logger.debug { "Scrape job triggered" }
        scrapeService.process()
    }
}

@Service
class ScrapeService(
    val businessRepository: BusinessRepository,
    val builder: WebClient.Builder,
    val webClient: WebClient = builder.baseUrl("http://localhost:3002/v2/scrape").build(),
    val restClient: RestClient = RestClient.create("http://localhost:8080/api"),
) {

    @Transactional
    suspend fun process() {
        val pending = withContext(Dispatchers.IO) {
            businessRepository.findByStatusIn(listOf(ScrapeStatus.REQUESTED, ScrapeStatus.PROCESSING))
        }
        val processing = pending.filter { it.status == ScrapeStatus.PROCESSING }
        if (processing.isNotEmpty()) return // skip if there is a scrape that is still processing

        pending.lastOrNull { it.status == ScrapeStatus.REQUESTED }?.let { requested ->
            requested.status = ScrapeStatus.PROCESSING
            businessRepository.save(requested)

            scrape(requested.url).let { response ->
                logger.debug { "Scraped: ${response.data.metadata?.title}" }
                val processing = businessRepository.findById(requested.id).get()
                processing.data = response.data
                processing.summary = response.data.summary
                processing.name = response.data.metadata?.title
                processing.status = ScrapeStatus.PROCESSED
                update(processing)
            }
        }
    }

    fun update(requested: Business) {
        val result = restClient
            .put()
            .uri("/business/{id}", requested.id)
            .contentType(MediaType.APPLICATION_JSON)
            .body(requested)
            .retrieve()
            .body<String>()
        logger.debug { "Result $result" }
    }

    suspend fun scrape(url: String): FirecrawlResponse {
        return webClient
            .post()
            .bodyValue(FirecrawlRequest(url))
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .awaitBody<FirecrawlResponse>()
    }
}
