# Sample Excel Schema Format

This document shows how to structure your Excel file for generating backend services.

## Excel File Structure

Create an Excel file (.xlsx) with the following structure:

### Sheet 1: User (Sheet name becomes the Entity name)

| FieldName    | DataType      | Nullable | PrimaryKey | Unique | Length | Validations       |
|--------------|---------------|----------|------------|--------|--------|-------------------|
| id           | Long          | false    | true       | true   |        |                   |
| firstName    | String        | false    | false      | false  | 50     |                   |
| lastName     | String        | false    | false      | false  | 50     |                   |
| email        | String        | false    | false      | true   | 100    | email             |
| age          | Integer       | true     | false      | false  |        | min:18,max:120    |
| phoneNumber  | String        | true     | false      | false  | 20     | pattern:^[0-9]+$  |
| active       | Boolean       | false    | false      | false  |        |                   |
| createdDate  | LocalDateTime | false    | false      | false  |        |                   |

### Sheet 2: Product (Each additional sheet creates another entity)

| FieldName    | DataType   | Nullable | PrimaryKey | Unique | Length | Validations |
|--------------|------------|----------|------------|--------|--------|-------------|
| id           | Long       | false    | true       | true   |        |             |
| name         | String     | false    | false      | false  | 100    |             |
| description  | String     | true     | false      | false  | 500    |             |
| price        | BigDecimal | false    | false      | false  |        | min:0       |
| stock        | Integer    | false    | false      | false  |        | min:0       |
| sku          | String     | false    | false      | true   | 50     |             |
| active       | Boolean    | false    | false      | false  |        |             |
| createdDate  | LocalDateTime | false | false      | false  |        |             |

### Sheet 3: Order

| FieldName    | DataType      | Nullable | PrimaryKey | Unique | Length | Validations |
|--------------|---------------|----------|------------|--------|--------|-------------|
| id           | Long          | false    | true       | true   |        |             |
| orderNumber  | String        | false    | false      | true   | 50     |             |
| orderDate    | LocalDate     | false    | false      | false  |        |             |
| totalAmount  | BigDecimal    | false    | false      | false  |        | min:0       |
| status       | String        | false    | false      | false  | 20     |             |
| customerName | String        | false    | false      | false  | 100    |             |
| shippingAddr | String        | true     | false      | false  | 500    |             |

## Column Descriptions

1. **FieldName** - The name of the field in camelCase (e.g., firstName, emailAddress)
2. **DataType** - Java data type: String, Integer, Long, Boolean, LocalDate, LocalDateTime, BigDecimal, etc.
3. **Nullable** - true/false, yes/no, y/n - Whether the field can be null
4. **PrimaryKey** - true/false, yes/no, y/n - Mark one field per entity as the primary key
5. **Unique** - true/false, yes/no, y/n - Whether the field must have unique values
6. **Length** - Maximum length for String fields (e.g., 50, 100, 255)
7. **Validations** - Comma-separated validation rules:
   - `email` - Email format validation
   - `min:N` - Minimum numeric value (e.g., min:18)
   - `max:N` - Maximum numeric value (e.g., max:120)
   - `pattern:REGEX` - Regular expression pattern (e.g., pattern:^[0-9]+$)

## Generated Code Structure

For each sheet (entity), the generator will create:

```
src/main/java/com/example/demo/
├── controller/
│   ├── UserController.java
│   ├── ProductController.java
│   └── OrderController.java
├── dto/
│   ├── UserDto.java
│   ├── ProductDto.java
│   └── OrderDto.java
├── entity/
│   ├── User.java
│   ├── Product.java
│   └── Order.java
├── repository/
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   └── OrderRepository.java
└── service/
    ├── UserService.java
    ├── ProductService.java
    ├── OrderService.java
    └── impl/
        ├── UserServiceImpl.java
        ├── ProductServiceImpl.java
        └── OrderServiceImpl.java
```

## Tips

1. Always include one field with `PrimaryKey = true` in each entity
2. Use appropriate data types for your business requirements
3. Add validation rules to generate DTOs with proper Bean Validation annotations
4. Keep field names in camelCase for Java conventions
5. Use descriptive entity names (sheet names) that represent your domain objects

## Next Steps

After generating the project:

1. Configure your database connection in `application.properties`
2. Complete the TODO sections in service implementations (entity-to-DTO mapping)
3. Add custom business logic as needed
4. Add exception handling
5. Write tests for your endpoints
6. Run and test your API endpoints
