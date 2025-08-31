#!/bin/bash

# Setup script for local embedding models
echo "🚀 Setting up local embedding models for vector search..."

# Create models directory
mkdir -p ./models
echo "📁 Created models directory: ./models"

# Check if Python is available for alternative setup
if command -v python3 &> /dev/null; then
    echo "🐍 Python 3 detected - you can also use Python-based embeddings"
    echo "   Set vector.embedding.provider=python in application.yml"
fi

# Check Java version
java_version=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
echo "☕ Java version: $java_version"

# Check Maven
if command -v mvn &> /dev/null; then
    echo "📦 Maven detected"
else
    echo "❌ Maven not found - please install Maven to build the project"
fi

echo ""
echo "🔧 Configuration:"
echo "   - Set vector.embedding.provider=local in application.yml"
echo "   - Model will be automatically downloaded to ./models on first run"
echo "   - Default model: sentence-transformers/all-MiniLM-L6-v2"
echo ""
echo "📚 To use OpenAI embeddings instead:"
echo "   - Set vector.embedding.provider=openai"
echo "   - Set OPENAI_API_KEY environment variable"
echo ""
echo "✅ Setup complete! Run 'mvn spring-boot:run' to start the application"
