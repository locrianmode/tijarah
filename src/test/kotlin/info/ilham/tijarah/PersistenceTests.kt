package info.ilham.tijarah

import info.ilham.tijarah.domain.BusinessRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest

@DataJpaTest
class PersistenceTests {

    @Autowired
    private lateinit var businessRepository: BusinessRepository

    fun save() {

    }
}
