# Omni-Channel Finance Management API

A comprehensive finance management REST API built with Spring Boot 3 and Java 17, providing complete management for users, accounts, portfolios, preferences, and maker-checker approval workflows.

## Features

- **User Management**: Full CRUD operations for users with role-based access (CUSTOMER, ADMIN, MAKER, CHECKER)
- **Account Management**: Multi-currency account management (Savings, Checking, Investment, Credit, Loan, Fixed Deposit)
- **Portfolio Management**: Investment portfolio tracking with performance analytics
- **Maker-Checker Workflow**: Approval workflows for sensitive financial operations
- **Preferences Management**: User preferences for notifications, digital tokens, and login settings
- **Real-time Data**: Live balance calculations and portfolio performance tracking
- **Multi-currency Support**: Support for USD, EUR, GBP, JPY, CHF, SGD currencies
- **Comprehensive API Documentation**: Full Swagger/OpenAPI documentation with contact info and licensing
- **Sample Data**: Pre-loaded with 20 users, 100 accounts, and 100 portfolios for testing
- **Custom Repository Implementations**: EntityManager-based queries for advanced database operations
- **Request/Response Filtering**: Authentication and logging filters for enhanced security and monitoring
- **Production-Ready**: Jetty server, connection pooling, query timeouts, and JVM optimization settings

## Technology Stack

- **Java 17**
- **Spring Boot 3.3.4** (updated from 3.1.2)
- **Spring Data JPA** with custom EntityManager implementations
- **H2 Database** (for development)
- **Jetty Server** (instead of Tomcat)
- **Jackson JSON Processing** with JSR-310 support
- **Lombok** for code generation
- **Jakarta Bean Validation**
- **Swagger/OpenAPI 3** for API documentation
- **Maven** for build management
- **Apache Commons Lang3** for utilities

## Project Structure

```
src/main/java/com/omnichannel/
├── config/                     # Configuration classes
│   ├── DatabaseConfiguration.java
│   ├── ServiceConfiguration.java
│   ├── OpenApiConfiguration.java
│   ├── WebConfiguration.java
│   ├── FilterConfiguration.java
│   └── SampleDataLoader.java
├── controller/                 # REST Controllers
│   ├── AccountController.java
│   ├── UserController.java
│   ├── PortfolioController.java
│   ├── MakerCheckerController.java
│   ├── NotificationPreferenceController.java
│   ├── DigitalTokenPreferenceController.java
│   └── LoginPreferenceController.java
├── filter/                     # Request/Response Filters
│   ├── AuthFilter.java
│   └── LoggingFilter.java
├── model/
│   └── entity/                 # JPA Entities
│       ├── User.java
│       ├── Account.java
│       ├── Portfolio.java
│       ├── NotificationPreference.java
│       ├── DigitalTokenPreference.java
│       ├── LoginPreference.java
│       ├── PendingRequest.java
│       └── ApprovalWorkflow.java
├── repository/                 # JPA Repositories
│   ├── UserRepository.java
│   ├── AccountRepository.java
│   ├── AccountRepositoryCustom.java
│   ├── PortfolioRepository.java
│   ├── NotificationPreferenceRepository.java
│   ├── DigitalTokenPreferenceRepository.java
│   ├── LoginPreferenceRepository.java
│   ├── PendingRequestRepository.java
│   ├── ApprovalWorkflowRepository.java
│   └── impl/
│       └── AccountRepositoryCustomImpl.java  # EntityManager implementations
├── service/                    # Service interfaces and implementations
│   ├── UserService.java
│   ├── AccountService.java
│   ├── PortfolioService.java
│   ├── MakerCheckerService.java
│   ├── NotificationPreferenceService.java
│   ├── DigitalTokenPreferenceService.java
│   ├── LoginPreferenceService.java
│   └── impl/
│       ├── UserServiceImpl.java
│       ├── AccountServiceImpl.java
│       ├── PortfolioServiceImpl.java
│       ├── MakerCheckerServiceImpl.java
│       ├── NotificationPreferenceServiceImpl.java
│       ├── DigitalTokenPreferenceServiceImpl.java
│       └── LoginPreferenceServiceImpl.java
├── exception/                  # Global exception handling
│   └── GlobalExceptionHandler.java
└── OmniChannelApiApplication.java
```

## Quick Start

### Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **Git**

### Installation & Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd omni
   ```

2. **Build the application**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080`

4. **Run as JAR file (Production)**
   
   First, build the JAR file:
   ```bash
   mvn clean package
   ```
   
   Then run with production settings and JVM optimizations:
   ```bash
   java -Dspring.profiles.active=prod \
        -XX:+HeapDumpOnOutOfMemoryError \
        -XX:HeapDumpPath=/Users/khairulanshar/java/dump/heapdump-`date +%s`.hprof \
        -Xms512m \
        -Xmx1024m \
        -jar target/omni-api-1.0.0.jar
   ```
   
   **JVM Arguments Explained:**
   - `-Dspring.profiles.active=prod` - Activates production profile
   - `-XX:+HeapDumpOnOutOfMemoryError` - Creates heap dump on OOM errors
   - `-XX:HeapDumpPath=...` - Specifies heap dump location with timestamp
   - `-Xms512m` - Sets initial heap size to 512MB
   - `-Xmx1024m` - Sets maximum heap size to 1GB

### Database Access

**H2 Console**: Access the H2 database console at:
- URL: `http://localhost:8080/api/v1/h2-console`
- JDBC URL: `jdbc:h2:mem:omnidb`
- Username: `sa`
- Password: `password`

### API Documentation

**Swagger UI**: Interactive API documentation available at:
- `http://localhost:8080/api/v1/swagger-ui.html`

**OpenAPI JSON**: Raw API specification at:
- `http://localhost:8080/api/v1/api-docs`

### Sample Data

The application automatically loads sample data on startup:
- **20 Users** with different roles (CUSTOMER, ADMIN, MAKER, CHECKER)
- **100 Accounts** (5 per user) across different types and currencies
- **100 Portfolios** (5 per user) with varied performance metrics
- **User Preferences** for notifications, digital tokens, and login settings

## API Endpoints

### Base URL
All endpoints are prefixed with: `http://localhost:8080/api/v1`

### User Management
- `GET /users` - List all users (paginated)
- `GET /users/{id}` - Get user by ID
- `POST /users` - Create new user
- `PUT /users/{id}` - Update user
- `DELETE /users/{id}` - Delete user

### Account Management
- `GET /accounts` - List all accounts (paginated, sortable)
- `GET /accounts/{id}` - Get account by ID
- `POST /accounts` - Create new account
- `PUT /accounts/{id}` - Update account
- `DELETE /accounts/{id}` - Delete account

### Portfolio Management
- `GET /portfolios` - List all portfolios (paginated)
- `GET /portfolios/{id}` - Get portfolio by ID
- `POST /portfolios` - Create new portfolio
- `PUT /portfolios/{id}` - Update portfolio
- `DELETE /portfolios/{id}` - Delete portfolio

### Maker-Checker Workflow
- `GET /maker-checker/pending-requests` - List pending requests
- `GET /maker-checker/pending-requests/{id}` - Get pending request details
- `POST /maker-checker/pending-requests` - Submit new request for approval
- `POST /maker-checker/pending-requests/{id}/approve` - Approve request
- `POST /maker-checker/pending-requests/{id}/reject` - Reject request

### Preferences Management
- `GET /notification-preferences` - List notification preferences
- `GET /digital-token-preferences` - List digital token preferences  
- `GET /login-preferences` - List login preferences
- Create/Update/Delete operations available for all preference types

### Example API Calls

```bash
# Get all accounts (first page, 10 items, sorted by balance descending)
curl "http://localhost:8080/api/v1/accounts?page=0&size=10&sort=balance,desc"

# Get user by ID
curl "http://localhost:8080/api/v1/users/1"

# Create new account
curl -X POST "http://localhost:8080/api/v1/accounts" \
  -H "Content-Type: application/json" \
  -d '{
    "accountName": "My Savings",
    "accountType": "SAVINGS",
    "balance": 1000.00,
    "currency": "USD",
    "userId": 1
  }'
```

## Data Models

### Key Entities

- **User**: Customer or admin with roles and contact information
- **Account**: Financial accounts with balances, types, and currency support
- **Portfolio**: Investment portfolios with performance tracking
- **NotificationPreference**: User notification settings
- **DigitalTokenPreference**: Digital payment and token preferences
- **LoginPreference**: Authentication and security preferences
- **PendingRequest**: Maker-checker workflow requests awaiting approval
- **ApprovalWorkflow**: Approval process definitions and rules

### Entity Relationships
See [ERD.md](ERD.md) for complete database schema and relationships.

## Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Server configuration
server.servlet.context-path=/api/v1
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:omnidb
spring.datasource.username=sa
spring.datasource.password=password
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Connection Pool Settings
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.maximum-pool-size=10

# JPA Configuration
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.format-sql=true
spring.jpa.properties.jakarta.persistence.query.timeout=30000

# Swagger/OpenAPI
springdoc.api-docs.enabled=true
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.enabled=true
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operations-sorter=alpha
springdoc.swagger-ui.tags-sorter=alpha

# Actuator endpoints
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when_authorized

# Logging
logging.level.com.omnichannel=DEBUG
logging.level.org.hibernate.SQL=DEBUG
```

## Development

### Building
```bash
mvn clean compile
```

### Testing
```bash
mvn test
```

### Packaging
```bash
mvn clean package
```

### Running with specific profile
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Maven Compiler Configuration
The project uses explicit Maven compiler settings:
```bash
# Check effective POM with resolved versions
mvn help:effective-pom

# View dependency tree
mvn dependency:tree
```

## Architecture Highlights

### Custom Repository Pattern
The application implements custom repository interfaces with EntityManager for advanced queries:

```java
// Custom repository interface
public interface AccountRepositoryCustom {
    List<Account> findActiveAccountsByUserIdWithEntityManager(Long userId);
}

// EntityManager implementation
@Repository
public class AccountRepositoryCustomImpl implements AccountRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;
    
    // Custom query implementation with timeout control
}
```

### Service Configuration
Services are configured via `@Configuration` classes instead of `@Service` annotations:

```java
@Configuration
public class ServiceConfiguration {
    @Bean
    public AccountService accountService(AccountRepository repository) {
        return new AccountServiceImpl(repository);
    }
}
```

### Filter Chain
Request/response processing includes:
- **AuthFilter**: Authentication and authorization
- **LoggingFilter**: Request/response logging for monitoring

## Database Schema

The application uses an H2 in-memory database with the following main tables:
- `users` - User account information with roles and contact details
- `accounts` - Financial accounts with balances, types, and currency support
- `portfolios` - Investment portfolios with performance tracking
- `notification_preferences` - User notification settings and delivery preferences
- `digital_token_preferences` - Digital payment and token management preferences
- `login_preferences` - Authentication and security preferences
- `pending_requests` - Maker-checker workflow requests awaiting approval
- `approval_workflows` - Approval process definitions and business rules

### Advanced Database Features

- **Connection Pooling**: HikariCP with 10 max connections and 30-second timeout
- **Query Timeout**: 30-second default timeout for all JPA queries
- **Custom Repositories**: EntityManager implementations for complex queries
- **Transaction Management**: `@Transactional` with configurable timeouts and read-only optimizations
- **SQL Logging**: Detailed SQL logging with parameter binding for debugging

For detailed schema information, see [ERD.md](ERD.md).

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.