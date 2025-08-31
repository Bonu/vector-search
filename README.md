# Vector Search Application

A production-ready Spring Boot application for semantic document search using vector databases.

## Features

- ✅ Vector database integration (Qdrant)
- ✅ Multiple embedding providers (OpenAI, Sentence Transformers)
- ✅ Document chunking and batch processing
- ✅ Hybrid search (vector + keyword)
- ✅ Caching and performance optimization
- ✅ Rate limiting and security
- ✅ Comprehensive monitoring and metrics
- ✅ RESTful API with OpenAPI documentation
- ✅ Async processing capabilities
- ✅ Production deployment configurations

## Quick Start

### 1. Prerequisites
- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- OpenAI API key (for OpenAI embeddings) OR local embedding model setup

### 2. Environment Setup
```bash
# Clone the repository
git clone <your-repo-url>
cd vector-search-app

# For OpenAI embeddings (optional)
export OPENAI_API_KEY=your_openai_api_key_here

# For local embeddings
./scripts/setup_local_embedding.sh

# Start dependencies
docker-compose up -d qdrant postgres
```

### 3. Build and Run
```bash
# Build the application
mvn clean install

# Run locally
mvn spring-boot:run

# Or run with Docker
docker-compose up --build
```

### 4. Access the Application
- API Base URL: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- Actuator Health: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/metrics

## API Usage Examples

### Add a Document
```bash
curl -X POST http://localhost:8080/api/v1/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Machine Learning Guide",
    "content": "A comprehensive guide to machine learning algorithms...",
    "metadata": {
      "category": "education",
      "author": "Jane Doe"
    }
  }'
```

### Search Documents
```bash
curl -X POST http://localhost:8080/api/v1/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "machine learning algorithms",
    "topK": 5,
    "scoreThreshold": 0.7
  }'
```

### Hybrid Search
```bash
curl -X POST "http://localhost:8080/api/v2/search/hybrid?vectorWeight=0.8" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "artificial intelligence",
    "topK": 10
  }'
```

### Batch Document Upload
```bash
curl -X POST http://localhost:8080/api/v2/documents/batch \
  -H "Content-Type: application/json" \
  -d '[
    {
      "title": "Doc 1",
      "content": "Content 1..."
    },
    {
      "title": "Doc 2", 
      "content": "Content 2..."
    }
  ]'
```

## Configuration

### Application Properties
Key configuration options in `application.yml`:

```yaml
vector:
  database:
    url: http://localhost:6333
    collection-name: documents
    vector-size: 384  # 1536 for OpenAI, 384 for sentence-transformers
  
  embedding:
    provider: local  # Options: local, openai
    model: sentence-transformers/all-MiniLM-L6-v2
    cache-dir: ./models
    
    # For OpenAI provider
    # provider: openai
    # model: text-embedding-3-small
    # api-key: ${OPENAI_API_KEY}

app:
  rate-limiting:
    enabled: true
    requests-per-hour: 1000
  
  caching:
    enabled: true
    ttl-hours: 1
```

### Local Embedding Models

The application supports local embedding models using DJL (Deep Java Library) and sentence-transformers:

**Benefits:**
- No API costs or rate limits
- Works offline
- Faster inference for local deployments
- Privacy-focused (no data sent to external services)

**Setup:**
```bash
# Run the setup script
./scripts/setup_local_embedding.sh

# Or manually create models directory
mkdir -p ./models
```

**Available Models:**
- `sentence-transformers/all-MiniLM-L6-v2` (default, 384 dimensions)
- `sentence-transformers/all-mpnet-base-v2` (768 dimensions)
- `sentence-transformers/paraphrase-multilingual-MiniLM-L12-v2` (384 dimensions, multilingual)

**Switching Providers:**
- Set `vector.embedding.provider=local` for local models
- Set `vector.embedding.provider=openai` for OpenAI API
- The application automatically downloads and caches models on first use

## Monitoring and Observability

### Metrics Available
- `vector_search_requests_total` - Total search requests
- `documents_added_total` - Total documents added
- `embedding_generation_duration` - Embedding generation time
- `vector_search_duration` - Vector search time
- `active_sessions` - Current active sessions
- `cache_hit_rate` - Cache hit percentage

### Health Checks
- `/actuator/health` - Overall application health
- `/actuator/health/qdrant` - Vector database health
- `/actuator/health/db` - SQL database health

## Production Deployment

### Environment Variables
```bash
DB_USERNAME=vectorsearch
DB_PASSWORD=your-secure-password

# Vector Database
VECTOR_DB_URL=http://qdrant:6333

# Embedding Service
OPENAI_API_KEY=your-openai-api-key

# Application
SPRING_PROFILES_ACTIVE=prod
```

### Docker Compose
```yaml
version: '3.8'
services:
  qdrant:
    image: qdrant/qdrant
    ports:
      - "6333:6333"
      - "6334:6334"
    volumes:
      - qdrant_data:/qdrant/storage
  
  vector-search:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - qdrant
    environment:
      - VECTOR_DATABASE_URL=http://qdrant:6333
      - OPENAI_API_KEY=${OPENAI_API_KEY}

volumes:
  qdrant_data:
```

## Security Best Practices

1. **API Authentication**: Implement JWT or API key authentication
2. **Rate Limiting**: Configure appropriate limits based on usage patterns
3. **Input Validation**: Validate and sanitize all user inputs
4. **HTTPS**: Always use HTTPS in production
5. **Environment Variables**: Never hardcode secrets in configuration files

## Troubleshooting

### Common Issues

1. **Connection to Qdrant fails**
   - Verify Qdrant is running: `curl http://localhost:6333/health`
   - Check network connectivity and firewall settings

2. **Embedding generation errors**
   - Verify OpenAI API key is valid
   - Check API rate limits and quotas
   - Monitor embedding service logs

3. **Slow search performance**
   - Check vector database indexing settings
   - Monitor cache hit rates
   - Consider reducing vector dimensions

## API Documentation

Once the application is running, visit:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## License

This project is licensed under the MIT License.
