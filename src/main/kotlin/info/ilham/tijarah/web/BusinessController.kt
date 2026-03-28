package info.ilham.tijarah.web

import info.ilham.tijarah.domain.Business
import info.ilham.tijarah.domain.BusinessRepository
import info.ilham.tijarah.domain.BusinessSummary
import info.ilham.tijarah.domain.ScrapeStatus
import info.ilham.tijarah.domain.Website
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.*

private val logger = KotlinLogging.logger {}

@RestController
@RequestMapping("/api")
class BusinessController(val businessRepository: BusinessRepository) {

    @PostMapping("/business")
    fun add(@RequestBody website: Website): ResponseEntity<String> {
        logger.debug { "Adding $website" }
        val existing = businessRepository.findByUrl(url = website.url)
        if (existing.isNotEmpty()) return ResponseEntity.ok().build()

        val business = businessRepository.saveAndFlush(Business(url = website.url))
        return ResponseEntity.ok(business.url)
    }

    @PutMapping("/business/{id}")
    fun update(@PathVariable id: UUID, @RequestBody business: Business): ResponseEntity<String> {
        logger.debug { "Updating $business" }
        val existing = businessRepository.findById(id)
        if (existing.isEmpty) return ResponseEntity.notFound().build()

        val updated = existing.get().apply {
            data = business.data
            summary = business.summary
            name = business.name
            status = ScrapeStatus.PROCESSED
        }
        businessRepository.save(updated)
        return ResponseEntity.ok(updated.url)
    }

    @GetMapping("/business")
    fun list(pageable: Pageable): Page<BusinessSummary> {
        return businessRepository.findAllBy(pageable)
    }

}
