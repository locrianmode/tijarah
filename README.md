## Prerequisites

1. Install Docker
2. Install JDK 25
3. Install Ollama

## Clone the repository
1. `git clone https://github.com/locrianmode/tijarah.git`

## Run a local instance of Firecrawl with Ollama

1. Clone firecrawl `git clone https://github.com/firecrawl/firecrawl`
2. `cd firecrawl`
3. e.g. `cp tijarah/.env .` Make changes to .env to point to your local Ollama instance, e.g.
    ```
    OLLAMA_BASE_URL=http://localhost:11434/v1
    MODEL_NAME=qwen3:4b
    MODEL_EMBEDDING_NAME=nomic-embed-text
    OPENAI_BASE_URL=http://localhost:11434/v1
    ```
    Make sure to expose your Ollama over the network, under the Ollama settings.
4. Download the models<br/>
   ```
   ollama pull qwen3:4b`
   ollama pull nomic-embed-text
   ```
5. `docker-compose up -d`

## Run the application
1. `cd tijarah`
2. `./mvnw spring-boot:run`

## Test a single website

Using VS Code REST Client extension, or Intellij (Ultimate) HTTP Client, test adding a single website:
```
POST http://localhost:8080/api/business
Content-Type: application/json

{
  "url": "http://stellarcg.com/"
}
```
There is a scheduler that runs every 10 seconds to scrape (using firecrawl) an added website, summarize the content and save it to the database.
Depending on the size of the website, and your hardware (CPU/GPU), the processing may take longer to complete.

Test that the website has been added:
```
GET http://localhost:8080/api/business
Content-Type: application/json
```

## Roadmap

- [ ] Use [Astro](https://astro.build) to build the frontend.
- [ ] Search engine (elasticsearch)
- [ ] RAG features
- [ ] AI Chat interface



