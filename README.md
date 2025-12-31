# Tamara Interview Application

A production-ready Spring Boot application demonstrating best practices in code structure, testing, and database management.

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/tamara/interview/
│   │   ├── InterviewApplication.java          # Main application class
│   │   ├── config/                            # Configuration classes
│   │   │   ├── ActuatorConfig.java           # Health check configuration
│   │   │   ├── JpaConfig.java                # JPA configuration
│   │   │   └── SwaggerConfig.java           # API documentation
│   │   ├── controller/                        # REST controllers
│   │   │   └── ExampleEntityController.java
│   │   ├── dto/                               # Data Transfer Objects
│   │   │   ├── ApiResponse.java
│   │   │   └── ErrorResponse.java
│   │   ├── exception/                         # Exception handling
│   │   │   ├── BusinessException.java
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ResourceNotFoundException.java
│   │   ├── model/                             # Entity models
│   │   │   ├── BaseEntity.java
│   │   │   └── ExampleEntity.java
│   │   ├── repository/                        # Data access layer
│   │   │   └── ExampleEntityRepository.java
│   │   └── service/                           # Business logic
│   │       └── ExampleEntityService.java
│   └── resources/
│       ├── application.yml                    # Application configuration
│       ├── logback-spring.xml                 # Logging configuration
│       └── db/changelog/                      # Database migrations
│           └── db.changelog-master.xml
└── test/
    ├── java/com/tamara/interview/
    │   ├── controller/                        # Controller tests
    │   ├── service/                           # Service tests
    │   ├── integration/                       # Integration tests
    │   └── exception/                         # Exception handler tests
    └── resources/
        └── application-test.yml               # Test configuration
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Gradle 8.0+ (or use Gradle Wrapper - included in project)
- PostgreSQL 12+ (for production)
- Docker (optional, for TestContainers)

**Note**: The project includes Gradle Wrapper (`gradlew`), so you don't need to install Gradle separately.

### Setup

1. **Clone and navigate to the project**
   ```bash
   cd /Users/skumarma/Projects
   ```

2. **Set up PostgreSQL database**
   ```bash
   # Create database
   createdb tamara_db_dev
   
   # Or using Docker
   docker run --name postgres-tamara -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=tamara_db_dev -p 5432:5432 -d postgres:15
   ```

3. **Configure environment variables** (optional)
   ```bash
   export DATABASE_URL=jdbc:postgresql://localhost:5432/tamara_db_dev
   export DATABASE_USERNAME=postgres
   export DATABASE_PASSWORD=postgres
   export SPRING_PROFILES_ACTIVE=dev
   ```

4. **Build the project**
   ```bash
   ./gradlew clean build
   ```
   
   **Note**: On Windows, use `gradlew.bat` instead of `./gradlew`

5. **Run the application**
   ```bash
   ./gradlew bootRun
   ```
   
   Or with a specific profile:
   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=dev'
   ```

## 🧪 Testing

### Run all tests
```bash
./gradlew test
```

### Run specific test class
```bash
./gradlew test --tests ExampleEntityServiceTest
```

### Run integration tests
```bash
./gradlew test --tests "*IntegrationTest"
```

### Test Coverage
```bash
./gradlew test jacocoTestReport
```

## 📚 API Documentation

Once the application is running, access:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## 🔍 Key Features

### ✅ Production-Ready Components

1. **Layered Architecture**
   - Controller → Service → Repository pattern
   - Clear separation of concerns
   - Dependency injection

2. **Exception Handling**
   - Global exception handler
   - Custom exception types
   - Proper HTTP status codes
   - Detailed error responses

3. **Validation**
   - Bean validation annotations
   - Custom validation logic
   - Clear error messages

4. **Database Management**
   - Liquibase for migrations
   - JPA with auditing
   - Optimistic locking
   - Connection pooling (HikariCP)

5. **Testing**
   - Unit tests with Mockito
   - Integration tests with @DataJpaTest
   - Edge case coverage
   - TestContainers support

6. **Monitoring & Logging**
   - Spring Boot Actuator
   - Health checks
   - Structured logging
   - Log levels per environment

7. **API Documentation**
   - Swagger/OpenAPI integration
   - Detailed endpoint documentation

## 🎯 Edge Cases Handled

- ✅ Null and empty input validation
- ✅ Duplicate name detection
- ✅ Non-existent resource handling
- ✅ Invalid ID handling (null, zero, negative)
- ✅ Empty search results
- ✅ Transaction rollback on errors
- ✅ Optimistic locking conflicts
- ✅ Database constraint violations

## 📝 Code Quality Practices

- **Clean Code**: Meaningful names, small methods, single responsibility
- **SOLID Principles**: Applied throughout the codebase
- **DRY**: Reusable components and utilities
- **Error Handling**: Comprehensive exception handling
- **Logging**: Appropriate log levels and messages
- **Documentation**: JavaDoc and inline comments where needed

## 🔧 Configuration Profiles

- **dev**: Development profile with detailed logging
- **test**: Test profile with H2 in-memory database
- **prod**: Production profile with optimized settings

## 📊 Database Schema

The application uses Liquibase for database migrations. The schema includes:
- Base entity with audit fields (created_at, updated_at, version)
- Indexes on frequently queried fields
- Proper constraints and relationships

## 🛠️ Development Workflow

1. **Create feature branch**
2. **Write tests first** (TDD approach)
3. **Implement feature**
4. **Run tests and ensure coverage**
5. **Update documentation**
6. **Create pull request**

## 📦 Dependencies

- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL Driver
- Liquibase
- Lombok
- MapStruct
- Swagger/OpenAPI
- TestContainers
- AssertJ
- Mockito

## 🚨 Important Notes

- Always run tests before committing
- Follow the existing code style
- Add tests for new features
- Update API documentation
- Handle edge cases properly
- Use appropriate logging levels

## 📞 Support

For questions or issues, please refer to the code comments or contact the development team.

---

**Built with ❤️ for Tamara Interview**
