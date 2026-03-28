package info.ilham.tijarah

//import info.ilham.tijarah.config.WebConfig
import info.ilham.tijarah.domain.Website
import info.ilham.tijarah.web.BusinessController
import org.assertj.core.api.Assertions
import org.junit.jupiter.api.MediaType
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ContextConfiguration
import org.springframework.test.web.servlet.assertj.MockMvcTester
import tools.jackson.databind.ObjectMapper

@WebMvcTest(controllers = [BusinessController::class])
//@ContextConfiguration(classes = [WebConfig::class])
class ControllerTests {

    @Autowired
    private lateinit var mockMvcTester: MockMvcTester

    @Autowired
    private lateinit var mapper: ObjectMapper

    @Test
    fun add() {
        val website = Website("https://themuslimbusinesses.com")
        Assertions.assertThat(
            mockMvcTester
                .post()
                .uri("/api/add")
                .contentType(MediaType.APPLICATION_JSON.toString())
                .content(mapper.writeValueAsString(website))
                .asyncExchange()
        )
            .hasStatusOk()
    }
}
