# Review Collector: AI-Powered Company Review Analysis System

## 1. Project Overview
The Review Collector is an intelligent system that automatically processes and analyzes company reviews using a combination of sentiment analysis and AI-driven insights. The system periodically processes reviews, extracts meaningful patterns, and provides actionable insights to companies.

### Core Workflow
```mermaid
graph LR
    A[Spring Boot] --> B[FastAPI]
    B --> C[Google Gemini]
    C --> B
    B --> A
    A --> D[(MySQL DB)]
```

## 2. Tech Stack
- **Primary Backend (Spring Boot 3.5.7)**
  - Review management & scheduling
  - Company data handling
  - Database operations
  - JWT-based authentication

- **AI Backend (FastAPI)**
  - Review analysis orchestration
  - Gemini API integration
  - Structured insight generation

- **AI/ML**
  - Google Gemini API for deep analysis
  - Local sentiment analysis for initial scoring

- **Database**
  - MySQL 8.1.0
  - JPA/Hibernate for ORM
  - Flyway for migrations (planned)

## 3. Architecture Summary

### Scheduled Analysis Flow

#### Review Processing (ReviewProcessorService)
- Runs every 5 minutes
- Processes all pending reviews through sentiment analysis
- Updates review status and creates alerts/suggestions
- Generates immediate alerts for negative reviews
- Creates action suggestions based on feedback content

#### Company Analysis (CompanyAnalysisService)
- Runs every hour
- Analyzes reviews for each company (or single company if configured)
- Fetches up to 100 reviews with status='processed_for_sentiment'
- Packages reviews into structured JSON
- Sends to FastAPI for advanced analysis
- Stores results in company_analysis table
- Can be configured to analyze specific company via `analysis.target.company`

### Key Components
- ReviewProcessorService: Initial sentiment processing
- CompanyAnalysisService: Orchestrates company-level analysis
- FastAPI Integration: Deep review analysis
- Alert System: Immediate notifications for critical reviews

## 4. Data Models

### Core Entities
```java
// Review
@Entity
public class Review {
    Long reviewId;
    String source;
    String username;
    Integer rating;
    String feedback;
    String sentiment;
    Double score;
    LocalDateTime timestamp;
    String status;
    Company company;
}

// CompanyAnalysis
@Entity
public class CompanyAnalysis {
    Long id;
    Company company;
    LocalDateTime analyzedAt;
    Double overallSentiment;
    String analysisJson;
}

// Company
@Entity
public class Company {
    Long companyId;
    String name;
    String sector;
    String description;
    List<User> users;
    List<Review> reviews;
}
```

## 5. Key Endpoints

### Spring Boot REST Endpoints

#### 1. Reviews API (`/api/reviews`)
| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|-----------|
| POST | `/collect` | Submit new review | `Review` object | Success message |
| GET | `/` | List all reviews | - | `List<Review>` |
| POST | `/process` | Process all pending reviews | - | Success message |
| POST | `/process/{id}` | Process specific review | - | Success message |

#### 2. Companies API (`/api/companies`)
| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|-----------|
| POST | `/` | Create company | `Company` object | Created company |
| GET | `/` | List all companies | - | `List<Company>` |
| GET | `/{id}` | Get company by ID | - | `Company` |
| DELETE | `/{id}` | Delete company | - | No content |

#### 3. Sectors API (`/api/sectors`)
| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|-----------|
| POST | `/` | Create sector | `Sector` object | Created sector |
| GET | `/` | List all sectors | - | `List<Sector>` |
| DELETE | `/{id}` | Delete sector | - | No content |

### FastAPI Integration

#### 1. Sentiment Analysis Client
- **Service**: `SentimentClient`
- **Endpoint**: Configured via `sentiment.api.url` in properties
- **Request**: Text content of review
- **Response**: Sentiment score, category, and alert flags
- **Error Handling**: Logs errors and throws runtime exceptions

#### 2. Company Analysis Client
- **Service**: `CompanyAnalysisClient`
- **Base URL**: Configured via `fastapi.base.url` (default: http://localhost:8000)
- **Endpoint**: `/analyze/company`
- **Request Format**:
  ```json
  {
    "company_name": "string",
    "reviews": [
      {
        "id": "integer",
        "text": "string",
        "sentiment_score": "float"
      }
    ]
  }
  ```
- **Response**: Aggregated analysis results with trends and insights

## 6. AI Prompt & Analysis Logic

### Review Processing Pipeline
1. **Initial Sentiment Analysis**
   - Quick scoring (0-1) for immediate alerts
   - Classification: Positive/Negative/Neutral

2. **Deep Analysis (Gemini)**
   - Sector categorization
   - Trend identification
   - Action item generation

### Analysis Categories
- Staff Performance
- Customer Service
- Product Quality
- Facilities/Infrastructure
- General Ambience
- Process Efficiency

### AI Response Structure
```json
{
  "overall_sentiment": 0.75,
  "sector_insights": {
    "customer_service": {
      "sentiment": 0.8,
      "trends": ["Quick response", "Professional staff"],
      "suggestions": ["Implement follow-up protocol"]
    }
  },
  "general_insights": ["Positive atmosphere", "Clean environment"],
  "improvement_areas": ["Wait times", "Parking facilities"]
}
```

## 7. Flow Summary

### Review Collection & Processing
1. Reviews enter system (API/CSV/External)
2. Initial sentiment analysis
3. Stored with status='processed_for_sentiment'

### Batch Analysis
1. Hourly scheduler activates
2. Collects unprocessed reviews per company
3. Sends to FastAPI for analysis
4. Receives structured insights
5. Updates company_analysis table
6. Marks reviews as 'PROCESSED'

## 8. Scalability Considerations

### Current Implementation
- One company processed per hour
- Batch size: 100 reviews
- Sequential processing

### Future Scaling Plans
- Async processing with CompletableFuture
- Multiple companies in parallel
- Review batch partitioning
- Rate limiting for API calls

## 9. Future Enhancements

### Planned Features
- Interactive dashboard for insights
- Real-time sentiment tracking
- Multi-language support
- Custom analysis rules per company

### Technical Improvements
- Gemini API rate limiting
- Caching layer for frequent queries
- Batch optimization
- Review archiving strategy

## 10. File Structure & Components

### Core Services
```
src/main/java/com/ReviewCollector/reviewCollector/
├── service/
│   ├── ReviewProcessorService.java     # Initial sentiment processing
│   ├── CompanyAnalysisService.java     # Company-level analysis
│   ├── AlertService.java               # Urgent notifications
│   └── SuggestionService.java          # Action items handling
├── model/
│   ├── Review.java                     # Review entity
│   ├── Company.java                    # Company entity
│   ├── CompanyAnalysis.java           # Analysis results
│   └── User.java                       # User management
├── repository/
│   ├── ReviewRepository.java           # Review data access
│   ├── CompanyRepository.java          # Company data access
│   └── CompanyAnalysisRepository.java  # Analysis storage
└── client/
    └── CompanyAnalysisClient.java      # FastAPI integration
```

### Database Migrations
```sql
src/main/resources/db/migration/
├── V1__initial_schema.sql
├── V2__add_review_actions.sql
└── V3__add_company_analysis.sql
```

## Getting Started

### Prerequisites
- Java 17
- MySQL 8.1+
- FastAPI server running on port 8000

### Configuration (application.properties)
```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/review_collector
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# FastAPI integration
fastapi.base.url=http://localhost:8000

# Scheduling
analysis.schedule.interval=3600000  # 1 hour

# Analysis Configuration
analysis.target.company=ABC Ltd     # Optional: Limit analysis to one company

# Connection Pool
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=2
spring.datasource.hikari.idle-timeout=10000
spring.datasource.hikari.max-lifetime=300000
spring.datasource.hikari.connection-timeout=20000
```

### Build & Run
```bash
./gradlew bootRun
```

## API Documentation
For detailed API documentation, visit:
- Spring Boot Swagger UI: http://localhost:8080/swagger-ui.html
- FastAPI Docs: http://localhost:8000/docs