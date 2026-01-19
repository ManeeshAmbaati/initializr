# Excel-to-Backend Service Generator

## Overview

Spring Initializr has been enhanced to support generating production-ready backend services from Excel schema files. This feature allows enterprises to rapidly create complete layered applications including entities, DTOs, repositories, services, and REST controllers.

## Excel Schema Format

### Sheet Structure

Each sheet in the Excel file represents one entity. The sheet name becomes the entity class name.

### Column Headers (Required)

| Column | Description | Example Values |
|--------|-------------|----------------|
| FieldName | Name of the field | id, firstName, email |
| DataType | Java data type | String, Integer, Long, Boolean, LocalDate, LocalDateTime, BigDecimal |
| Nullable | Whether field can be null | true, false, yes, no, y, n |
| PrimaryKey | Whether field is primary key | true, false, yes, no, y, n |
| Unique | Whether field must be unique | true, false, yes, no, y, n |
| Length | Maximum length (for strings) | 50, 100, 255 |
| Validations | Comma-separated validation rules | email, min:18, max:100, pattern:^[A-Z].*$ |

### Example Excel Schema

**Sheet Name: User**

| FieldName | DataType | Nullable | PrimaryKey | Unique | Length | Validations |
|-----------|----------|----------|------------|--------|--------|-------------|
| id | Long | false | true | true | | |
| firstName | String | false | false | false | 50 | |
| lastName | String | false | false | false | 50 | |
| email | String | false | false | true | 100 | email |
| age | Integer | true | false | false | | min:18,max:120 |
| active | Boolean | false | false | false | | |
| createdDate | LocalDateTime | false | false | false | | |

**Sheet Name: Product**

| FieldName | DataType | Nullable | PrimaryKey | Unique | Length | Validations |
|-----------|----------|----------|------------|--------|--------|-------------|
| id | Long | false | true | true | | |
| name | String | false | false | false | 100 | |
| description | String | true | false | false | 500 | |
| price | BigDecimal | false | false | false | | min:0 |
| stock | Integer | false | false | false | | min:0 |
| active | Boolean | false | false | false | | |

## Generated Code Structure

For each entity in the Excel file, the generator creates:

### 1. Entity Class (`entity` package)
- JPA annotations (@Entity, @Table, @Column)
- Primary key with @Id and @GeneratedValue
- Getters and setters
- Proper column constraints (nullable, unique, length)

### 2. DTO Class (`dto` package)
- Validation annotations (@NotNull, @NotBlank, @Size, @Email, @Min, @Max, @Pattern)
- No primary key field (managed by backend)
- Getters and setters

### 3. Repository Interface (`repository` package)
- Extends JpaRepository
- @Repository annotation
- Typed with entity and ID type

### 4. Service Interface (`service` package)
- Standard CRUD operations:
  - create(dto)
  - update(id, dto)
  - getById(id)
  - getAll()
  - delete(id)

### 5. Service Implementation (`service.impl` package)
- @Service annotation
- Implements service interface
- Autowired repository
- TODO comments for business logic implementation

### 6. REST Controller (`controller` package)
- @RestController with @RequestMapping
- RESTful endpoints:
  - POST /api/{entities} - Create
  - PUT /api/{entities}/{id} - Update
  - GET /api/{entities}/{id} - Get by ID
  - GET /api/{entities} - Get all
  - DELETE /api/{entities}/{id} - Delete
- @Valid for DTO validation
- ResponseEntity return types

## Supported Data Types

| Excel Type | Java Type |
|------------|-----------|
| String | String |
| Integer, Int | Integer |
| Long | Long |
| Double | Double |
| Float | Float |
| Boolean | Boolean |
| Date | java.util.Date |
| LocalDate | java.time.LocalDate |
| LocalDateTime | java.time.LocalDateTime |
| BigDecimal | java.math.BigDecimal |

## Supported Validations

| Validation | Description | Example |
|------------|-------------|---------|
| email | Email format validation | email |
| min:N | Minimum numeric value | min:18 |
| max:N | Maximum numeric value | max:120 |
| pattern:REGEX | Regex pattern matching | pattern:^[A-Z].*$ |

## How to Use

### 1. Create Excel Schema File
Create an Excel file (.xlsx) following the schema format above. Each sheet represents an entity.

### 2. Generate Project with Schema
When generating a Spring Boot project, you can include the Excel schema file to automatically generate all layers.

### 3. Generated Dependencies
The generated project will include:
- spring-boot-starter-data-jpa
- spring-boot-starter-web
- spring-boot-starter-validation
- Database driver (H2, MySQL, PostgreSQL, etc.)

### 4. Complete the Implementation
The generated service implementations contain TODO comments where you need to add:
- Entity-DTO mapping logic
- Business validation rules
- Error handling
- Transaction management

## Best Practices

1. **Always include an ID field** - Mark one field as PrimaryKey in each entity
2. **Use appropriate data types** - Choose types that match your business requirements
3. **Add validations** - Include validation rules in the Excel to generate proper DTO validation
4. **Keep names consistent** - Use camelCase for field names
5. **Review generated code** - Complete the TODO sections in service implementations

## Enterprise Features

The generated code includes enterprise-ready patterns:

- **Layered Architecture** - Clear separation of concerns
- **DTO Pattern** - Separate internal and external representations
- **Validation** - Bean Validation API integration
- **REST API** - Standard RESTful endpoints
- **Repository Pattern** - Spring Data JPA repositories
- **Dependency Injection** - Spring @Autowired
- **Exception Handling** - ResponseEntity for proper HTTP responses

## Example Project Structure

```
src/main/java/com/example/demo/
├── controller/
│   ├── UserController.java
│   └── ProductController.java
├── dto/
│   ├── UserDto.java
│   └── ProductDto.java
├── entity/
│   ├── User.java
│   └── Product.java
├── repository/
│   ├── UserRepository.java
│   └── ProductRepository.java
├── service/
│   ├── UserService.java
│   ├── ProductService.java
│   └── impl/
│       ├── UserServiceImpl.java
│       └── ProductServiceImpl.java
└── DemoApplication.java
```

## Next Steps

After generating your project:

1. **Configure database** - Update application.properties with your database settings
2. **Implement business logic** - Complete the service implementations
3. **Add exception handling** - Create custom exception handlers
4. **Add security** - Integrate Spring Security if needed
5. **Add API documentation** - Use SpringDoc OpenAPI for API docs
6. **Write tests** - Add unit and integration tests
7. **Deploy** - Package and deploy your application

## Support

For issues or questions about the Excel schema format or generated code, please refer to the Spring Initializr documentation or create an issue in the repository.
