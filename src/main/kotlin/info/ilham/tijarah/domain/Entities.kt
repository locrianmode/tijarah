package info.ilham.tijarah.domain

import io.hypersistence.utils.hibernate.type.json.JsonType
import jakarta.persistence.*
import org.hibernate.annotations.Type
import org.springframework.data.annotation.CreatedBy
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedBy
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.io.Serializable
import java.time.Instant
import java.util.*
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

interface BusinessRepository : JpaRepository<Business, UUID> {
    fun findByUrl(url: String): List<Business>
    fun findByStatusIn(statuses: List<ScrapeStatus>): List<Business>
    fun findAllBy(pageable: Pageable): Page<BusinessSummary>
}

interface BusinessSummary {
    val summary: String?
    val url: String?
    val name: String?
}

@Entity
class Business(
    @Column(unique = true, nullable = false)
    var url: String,
    var name: String? = null,
    @Column(columnDefinition = "text")
    var summary: String? = null,
    @Type(JsonType::class)
    @Column(columnDefinition = "jsonb")
    var data: Data? = null,
    @Enumerated(EnumType.STRING)
    var status: ScrapeStatus = ScrapeStatus.REQUESTED
) : BaseEntity()

@MappedSuperclass
@EntityListeners(AuditingEntityListener::class)
class BaseEntity(
    @Id
    @Column(columnDefinition = "uuid")
    var id: UUID = Uuid.generateV7().toJavaUuid(),
    @CreatedDate
    var createdAt: Instant? = null,
    @CreatedBy
    var createdBy: UUID? = null,
    @LastModifiedDate
    var updatedAt: Instant? = null,
    @LastModifiedBy
    var updatedBy: UUID? = null,
    @Version
    var version: Int = 0
) : Serializable
