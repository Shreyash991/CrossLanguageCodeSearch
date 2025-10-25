# Cross-Language Code Mapper

A RAG (Retrieval-Augmented Generation) powered Java microservices application that enables intelligent code search and mapping across different programming languages using vector embeddings and semantic search. Search and discover code patterns across multiple repositories simultaneously.

## ✨ Key Features

- **RAG-Powered Search** - Retrieval-Augmented Generation for intelligent code discovery
- **Multi-Repository Search** - Search across multiple uploaded repositories simultaneously
- **Multi-language Code Processing** - Supports Java, Python, JavaScript, TypeScript, Go, Swift, Kotlin, Ruby
- **Semantic Code Search** - Find code by meaning, not just keywords
- **Repository Analysis** - Clone and process entire GitHub repositories
- **Vector Embeddings** - Convert code into searchable vector representations
- **Intelligent Chunking** - Break down large files into meaningful segments
- **Cross-language Mapping** - Find similar code patterns across different languages
- **Microservices Architecture** - Scalable Java-based distributed system

## 🚀 Tech Stack

### Backend Services
- **Java 17** - Main programming language
- **Spring Boot 3.x** - Application framework
- **Spring Cloud** - Microservices architecture
- **Maven** - Dependency management
- **H2 Database** - In-memory database for development
- **JPA/Hibernate** - Data persistence layer

### AI & Vector Search
- **OpenAI API** - Text embeddings and language models
- **LangChain4j** - Java integration for LLM operations
- **Qdrant** - Vector database for semantic search
- **Text Embedding 3 Small** - OpenAI embedding model

### Frontend
- **React 18** - Frontend framework
- **TypeScript** - Type-safe JavaScript
- **Tailwind CSS** - Utility-first CSS framework
- **Axios** - HTTP client for API calls

### Infrastructure & DevOps
- **Docker & Docker Compose** - Containerization
- **Nginx** - Web server and reverse proxy
- **AWS Parameter Store** - Configuration management (optional)
- **Git** - Repository cloning and processing

### Code Processing
- **Apache Commons Compress** - ZIP file processing
- **Java NIO** - File system operations
- **Multi-language parsers** - Java, Python, JavaScript, TypeScript, Go, etc.

## 📸 Screenshots

### Repository Upload Interface
![Repository Upload](screenshots/upload-repo.png)
*Upload and process code repositories for semantic search*

### Code Search Results
![Code Search](screenshots/search-code.png)
*Intelligent code search across multiple programming languages*

### AWS Parameter Store Configuration
![Parameter Store](screenshots/parameter-store.png)
*Centralized configuration management with AWS Parameter Store*

## 🛠️ Quick Start

### Prerequisites
- **Docker & Docker Compose** installed
- **OpenAI API Key** (required)
- **AWS Credentials** (optional, has fallback)

### 1. Clone Repository
```bash
git clone <repository-url>
cd cross-language-mapper
```

### 2. Set Environment Variables

**Windows PowerShell:**
```powershell
$env:OPENAI_API_KEY="your_openai_api_key_here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="your_openai_api_key_here"
```

### 3. Configure Environment (Optional)
```bash
cp env.example .env
# Edit .env file with your actual values
```

### 4. Start Services
```bash
docker-compose up --build
```

### 5. Access Application
- **Frontend:** http://localhost:3000
- **Backend API:** http://localhost:8081
- **Config Service:** http://localhost:8083
- **Qdrant Dashboard:** http://localhost:6333/dashboard

## 🏗️ Architecture

### Microservices
1. **Frontend Service** - React application
2. **Code Mapper Service** - Main backend API
3. **Config Service** - Configuration management
4. **Qdrant** - Vector database

## 📁 Project Structure

```
cross-language-mapper/
├── backend/                 # Main Spring Boot application
├── config-service/         # AWS Parameter Store integration
├── frontend/               # React TypeScript application
├── docker-compose.yml      # Service orchestration
├── env.example            # Environment variables template
└── README.md              # This file
```

## 🔧 Configuration

The application supports multiple configuration sources:

1. **AWS Parameter Store** (Primary) - Centralized cloud configuration
2. **Environment Variables** - Docker and local development
3. **Application Properties** - Fallback configuration
4. **Hardcoded Defaults** - Last resort fallback

### Key Configuration Parameters
- `OPENAI_API_KEY` - Required for embeddings and AI features
- `QDRANT_HOST` - Vector database host (default: localhost)
- `AWS_REGION` - AWS region for Parameter Store (optional)
- `AWS_ACCESS_KEY_ID` - AWS credentials (optional)
- `AWS_SECRET_ACCESS_KEY` - AWS credentials (optional)

## 🚦 Health Checks

- **Application Health:** http://localhost:8081/actuator/health
- **Config Service Health:** http://localhost:8083/actuator/health
- **Qdrant Health:** http://localhost:6333/health

## 📊 Usage

1. **Upload Multiple Repositories:** Use the web interface to upload ZIP files or clone multiple GitHub repositories
2. **Process Code:** The system automatically parses and creates embeddings for supported file types across all repositories
3. **RAG-Powered Search:** Enter natural language queries to find relevant code snippets using retrieval-augmented generation
4. **Multi-Repository Results:** Get unified search results from all uploaded repositories simultaneously
5. **Cross-language Results:** Discover similar code patterns across different programming languages and repositories

## 🛡️ Security

- Secure parameter storage with AWS Parameter Store encryption
- Environment variable isolation
- CORS configuration for frontend-backend communication
- Input validation and sanitization

---

**Note:** This application requires an OpenAI API key to function. AWS Parameter Store is optional and the system will fall back to local configuration if AWS services are unavailable.