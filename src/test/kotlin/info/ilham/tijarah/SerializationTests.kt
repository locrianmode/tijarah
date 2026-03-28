package info.ilham.tijarah

import info.ilham.tijarah.domain.FirecrawlResponse
import org.junit.jupiter.api.Test
import org.springframework.core.io.ClassPathResource
import tools.jackson.databind.ObjectMapper
import java.io.File

class SerializationTests {

    @Test
    fun deserialize() {
        val file: File = ClassPathResource("stellarcg.com.json").file
//        val file: File = ClassPathResource("themuslimbusinesses.com.json").file
        val mapper = ObjectMapper()
        val response = mapper.readValue(file, FirecrawlResponse::class.java)
        println(response.data)

    }
}
