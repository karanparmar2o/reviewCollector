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
1. Hourly scheduler triggers per company
2. Fetches up to 100 reviews with status='processed_for_sentiment'
3. Packages reviews into structured JSON
4. Sends to FastAPI for advanced analysis
5. Stores results in company_analysis table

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

### Spring Boot Endpoints
- `GET /api/companies` - List all companies
- `GET /api/reviews` - List all reviews
- `POST /api/reviews` - Create new review
- `GET /api/companies/{id}/analysis` - Get latest company analysis
- `POST /scheduler/analyze/{companyId}` - Trigger manual analysis

### FastAPI Endpoints
- `POST /analyze/company` - Deep review analysis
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

### Configuration
```properties
# application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/review_collector
fastapi.base.url=http://localhost:8000
```

### Build & Run
```bash
./gradlew bootRun
```

## API Documentation
For detailed API documentation, visit:
- Spring Boot Swagger UI: http://localhost:8080/swagger-ui.html
- FastAPI Docs: http://localhost:8000/docs