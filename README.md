# Database Schema Crawler

A Spring Boot application that connects to MySQL/MariaDB databases and extracts complete schema metadata including tables, columns, relationships, and indexes.

## Architecture

The application follows a simple layered architecture:
- **Controller Layer**: REST endpoints for exposing schema data
- **Service Layer**: Core crawling logic using JDBC metadata APIs
- **Model Layer**: POJOs representing database schema elements
- **Config Layer**: Database connection configuration

## How It Works

1. Application connects to the database using JDBC
2. Uses `DatabaseMetaData` API to extract schema information
3. Processes metadata in three passes:
   - Pass 1: Extract tables, columns, primary keys, and indexes
   - Pass 2: Extract foreign key relationships
   - Pass 3: Detect and convert join tables to many-to-many relationships
4. Returns structured JSON response via REST API

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- JDBC for database metadata extraction
- MariaDB/MySQL
- Lombok for reducing boilerplate
- Maven for build management

## Setup

1. **Database Setup**
   ```sql
   CREATE DATABASE crawler_test_db;
   CREATE USER 'crawler_user'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON crawler_test_db.* TO 'crawler_user'@'localhost';
   ```

2. **Configure Database**
   
   Update `src/main/resources/application.properties`:
   ```properties
   db.url=jdbc:mariadb://localhost:3306/your_database
   db.username=your_username
   db.password=your_password
   db.driverClassName=org.mariadb.jdbc.Driver
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

## API Endpoints

### Get Database Schema
```
GET http://localhost:8080/crawler/schema
```

**Response Example:**
```json
{
  "dbName": "crawler_test_db",
  "tables": [
    {
      "tableName": "users",
      "className": "User",
      "columns": [
        {
          "columnName": "id",
          "fieldName": "id",
          "sqlTypeName": "INT",
          "javaType": "Integer",
          "length": 11,
          "primaryKey": true,
          "foreignKey": false,
          "nullable": false
        },
        {
          "columnName": "email",
          "fieldName": "email",
          "sqlTypeName": "VARCHAR",
          "javaType": "String",
          "length": 255,
          "primaryKey": false,
          "foreignKey": false,
          "nullable": false
        }
      ],
      "relationships": [
        {
          "type": "ONE_TO_MANY",
          "fieldName": "orders",
          "targetClass": "Order",
          "sourceColumn": "id",
          "targetColumn": "user_id"
        }
      ],
      "indexes": [
        {
          "indexName": "idx_email",
          "columnNames": ["email"],
          "unique": true
        }
      ]
    }
  ]
}
```

## Relationship Handling

The crawler intelligently detects different relationship types:

- **ONE_TO_MANY / MANY_TO_ONE**: Based on foreign key constraints
- **MANY_TO_MANY**: Automatically detected when a join table has:
  - Exactly 2 foreign keys
  - Composite primary key using both FK columns

Example: `order_items` table joining `orders` and `products` is detected as a many-to-many relationship.

## Testing

Create sample schema:
```sql
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    order_date DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE order_items (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);
```

## Project Structure

```
src/
├── main/
│   ├── java/com/dbcrawler/
│   │   ├── DbCrawlerApplication.java
│   │   ├── config/
│   │   │   └── DatabaseConfig.java
│   │   ├── controller/
│   │   │   └── SchemaController.java
│   │   ├── model/
│   │   │   ├── ColumnModel.java
│   │   │   ├── IndexModel.java
│   │   │   ├── RelationshipModel.java
│   │   │   ├── RelationshipTypes.java
│   │   │   ├── SchemaModel.java
│   │   │   └── TableModel.java
│   │   └── service/
│   │       └── DatabaseCrawlerService.java
│   └── resources/
│       └── application.properties
```

## Future Enhancements

- Support for PostgreSQL and other databases
- JSON configuration file support
- Additional endpoints for specific table metadata
- Export schema to different formats (SQL DDL, JPA entities)
- Web UI for visualizing relationships

## Author

Aaditya Gaikwad
