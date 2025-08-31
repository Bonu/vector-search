#!/bin/bash

echo "🚀 Setting up Vector Search Application..."

# Check if Java 17+ is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

echo "✅ Java version: $(java -version 2>&1 | head -n 1)"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven is not installed. Please install Maven 3.6 or higher."
    exit 1
fi

echo "✅ Maven version: $(mvn -version | head -n 1)"

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "⚠️  Docker is not installed. You'll need it for running Qdrant."
    echo "   Please install Docker and Docker Compose."
else
    echo "✅ Docker is installed"
fi

# Check if OpenAI API key is set
if [ -z "$OPENAI_API_KEY" ]; then
    echo "⚠️  OPENAI_API_KEY environment variable is not set."
    echo "   Please set it with: export OPENAI_API_KEY=your_api_key_here"
else
    echo "✅ OPENAI_API_KEY is set"
fi

echo ""
echo "📋 Next steps:"
echo "1. Set your OpenAI API key: export OPENAI_API_KEY=your_api_key_here"
echo "2. Start Qdrant: docker-compose up -d qdrant"
echo "3. Build the application: mvn clean install"
echo "4. Run the application: mvn spring-boot:run"
echo ""
echo "🌐 Access the application at: http://localhost:8080"
echo "📚 API documentation at: http://localhost:8080/swagger-ui.html"
echo "💚 Health check at: http://localhost:8080/actuator/health"
