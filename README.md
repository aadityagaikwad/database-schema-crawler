# MySQL Database Schema Crawler

This is my submission for Grafyn (Vistora) AI Data Engineering (Java) Assignment

This Spring Boot application connects to a MySQL/MariaDB database and extracts the complete information of the database including tables, columns, relationships, and indexes.

## Architecture:

- **Controller layer:** Exposes REST (REpresentational State Transfer) endpoints
- **Service layer:** Contains core logic using JDBC
- **Model layer:** Contains set of POJOs (Plain Old Java Objects) representing database elements
- **Configuration layer:** Contains the database connection configuration

## Workflow:

1. The application connects to the database through JDBC (Java Database Connection)
2. DatabaseMetaData interface is used to extract the information
3. The extracted metadata is processed in three parts:
   - Tables, columns, primary keys and indexes
   - Relationships
   - Table joins
4. The structured response is rendered in JSON format via the REST endpoints

## REST Endpoints:

1. `GET /crawler/schema` – returns the complete database schema
2. `GET /crawler/tables` – returns the list of all tables in the database
3. `GET /crawler/tables/{table_name}` – returns the information for the specified table
4. `GET /crawler/metadata` – returns the metadata of the database
