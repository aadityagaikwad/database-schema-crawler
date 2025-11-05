package com.dbcrawler.service;

import com.dbcrawler.config.DatabaseConfig;
import com.dbcrawler.model.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DatabaseCrawlerService {

    private final DatabaseConfig dbConfig;
    private final Map<String, TableModel> tables = new HashMap<>();

    public SchemaModel crawl() throws SQLException {
        tables.clear();
        SchemaModel schemaModel = new SchemaModel();

        try (Connection conn = DriverManager.getConnection(
                dbConfig.getUrl(), 
                dbConfig.getUsername(), 
                dbConfig.getPassword())) {
            
            DatabaseMetaData metaData = conn.getMetaData();
            schemaModel.setDbName(conn.getCatalog());

            crawlTables(metaData, conn.getCatalog());
            crawlRelationships(metaData, conn.getCatalog());
            processManyToManyRelationships();

            schemaModel.getTables().addAll(tables.values());
            return schemaModel;

        } catch (SQLException e) {
            System.err.println("Database crawling failed: " + e.getMessage());
            throw e;
        }
    }

    private void crawlTables(DatabaseMetaData metaData, String catalog) throws SQLException {
        try (ResultSet rs = metaData.getTables(catalog, null, "%", new String[]{"TABLE"})) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                TableModel table = new TableModel();
                table.setTableName(tableName);
                table.setClassName(toPascalCase(tableName));
                
                tables.put(tableName, table);

                crawlColumns(metaData, catalog, tableName, table);
                
                crawlPrimaryKeys(metaData, catalog, tableName, table);
                
                crawlIndexes(metaData, catalog, tableName, table);
            }
        }
    }

    private void crawlColumns(DatabaseMetaData metaData, String catalog, String tableName, TableModel table) throws SQLException {
        try (ResultSet rs = metaData.getColumns(catalog, null, tableName, "%")) {
            while (rs.next()) {
                ColumnModel col = new ColumnModel();
                col.setColumnName(rs.getString("COLUMN_NAME"));
                col.setFieldName(toCamelCase(col.getColumnName()));
                col.setSqlTypeName(rs.getString("TYPE_NAME"));
                col.setJavaType(mapSqlTypeToJavaType(col.getSqlTypeName()));
                col.setLength(rs.getInt("COLUMN_SIZE"));
                col.setNullable("YES".equals(rs.getString("IS_NULLABLE")));
                table.getColumns().add(col);
            }
        }
    }

    private void crawlPrimaryKeys(DatabaseMetaData metaData, String catalog, String tableName, TableModel table) throws SQLException {
        try (ResultSet rs = metaData.getPrimaryKeys(catalog, null, tableName)) {
            while (rs.next()) {
                String pkColName = rs.getString("COLUMN_NAME");
                table.getColumns().stream()
                        .filter(c -> c.getColumnName().equals(pkColName))
                        .findFirst()
                        .ifPresent(c -> c.setPrimaryKey(true));
            }
        }
    }

    private void crawlIndexes(DatabaseMetaData metaData, String catalog, String tableName, TableModel table) throws SQLException {
        Map<String, IndexModel> indexMap = new HashMap<>();

        try (ResultSet rs = metaData.getIndexInfo(catalog, null, tableName, false, false)) {
            while (rs.next()) {
                String indexName = rs.getString("INDEX_NAME");
                if (indexName == null || indexName.equalsIgnoreCase("PRIMARY")) {
                    continue;
                }
                String colName = rs.getString("COLUMN_NAME");
                boolean isNonUnique = rs.getBoolean("NON_UNIQUE");

                IndexModel index = indexMap.computeIfAbsent(indexName, k -> {
                    IndexModel newIdx = new IndexModel();
                    newIdx.setIndexName(k);
                    newIdx.setUnique(!isNonUnique);
                    return newIdx;
                });
                index.getColumnNames().add(colName);
            }
        }
        table.getIndexes().addAll(indexMap.values());
    }

    private void crawlRelationships(DatabaseMetaData metaData, String catalog) throws SQLException {
        for (TableModel table : tables.values()) {
            String tableName = table.getTableName();

            try (ResultSet rs = metaData.getImportedKeys(catalog, null, tableName)) {
                while (rs.next()) {
                    String pkTableName = rs.getString("PKTABLE_NAME");
                    String pkColumnName = rs.getString("PKCOLUMN_NAME");
                    String fkColumnName = rs.getString("FKCOLUMN_NAME");

                    TableModel targetTable = tables.get(pkTableName);
                    if (targetTable == null) continue;

                    table.getColumns().stream()
                            .filter(c -> c.getColumnName().equals(fkColumnName))
                            .findFirst()
                            .ifPresent(c -> c.setForeignKey(true));

                    RelationshipModel rel = RelationshipModel.builder()
                            .type(RelationshipTypes.MANY_TO_ONE)
                            .fieldName(toCamelCase(targetTable.getClassName()))
                            .targetClass(targetTable.getClassName())
                            .sourceColumn(fkColumnName)
                            .targetColumn(pkColumnName)
                            .build();
                    table.getRelationships().add(rel);
                }
            }

            try (ResultSet rs = metaData.getExportedKeys(catalog, null, tableName)) {
                while (rs.next()) {
                    String fkTableName = rs.getString("FKTABLE_NAME");
                    String fkColumnName = rs.getString("FKCOLUMN_NAME");
                    
                    TableModel sourceTable = tables.get(fkTableName);
                    if (sourceTable == null) continue;

                    RelationshipModel rel = RelationshipModel.builder()
                            .type(RelationshipTypes.ONE_TO_MANY)
                            .fieldName(toCamelCase(sourceTable.getClassName()) + "s")
                            .targetClass(sourceTable.getClassName())
                            .sourceColumn(rs.getString("PKCOLUMN_NAME"))
                            .targetColumn(fkColumnName)
                            .build();
                    table.getRelationships().add(rel);
                }
            }
        }
    }

    private void processManyToManyRelationships() {
        List<String> joinTablesToRemove = new ArrayList<>();

        for (TableModel table : tables.values()) {
            if (isJoinTable(table)) {
                joinTablesToRemove.add(table.getTableName());
                
                List<RelationshipModel> fks = table.getRelationships().stream()
                        .filter(r -> r.getType() == RelationshipTypes.MANY_TO_ONE)
                        .toList();

                if (fks.size() != 2) continue;

                RelationshipModel rel1 = fks.get(0);
                RelationshipModel rel2 = fks.get(1);
                
                TableModel table1 = tables.get(fromClassName(rel1.getTargetClass()));
                TableModel table2 = tables.get(fromClassName(rel2.getTargetClass()));

                RelationshipModel m2m_1 = RelationshipModel.builder()
                        .type(RelationshipTypes.MANY_TO_MANY)
                        .fieldName(toCamelCase(table2.getClassName()) + "s")
                        .targetClass(table2.getClassName())
                        .joinTable(table.getTableName())
                        .build();
                table1.getRelationships().add(m2m_1);

                RelationshipModel m2m_2 = RelationshipModel.builder()
                        .type(RelationshipTypes.MANY_TO_MANY)
                        .fieldName(toCamelCase(table1.getClassName()) + "s")
                        .targetClass(table1.getClassName())
                        .joinTable(table.getTableName())
                        .build();
                table2.getRelationships().add(m2m_2);

                table1.getRelationships().removeIf(r -> 
                    r.getType() == RelationshipTypes.ONE_TO_MANY && 
                    r.getTargetClass().equals(table.getClassName()));
                table2.getRelationships().removeIf(r -> 
                    r.getType() == RelationshipTypes.ONE_TO_MANY && 
                    r.getTargetClass().equals(table.getClassName()));
            }
        }
        joinTablesToRemove.forEach(tables::remove);
    }

    private boolean isJoinTable(TableModel table) {
        List<RelationshipModel> fks = table.getRelationships().stream()
                .filter(r -> r.getType() == RelationshipTypes.MANY_TO_ONE)
                .toList();
        if (fks.size() != 2) {
            return false;
        }

        List<ColumnModel> pks = table.getColumns().stream()
                .filter(ColumnModel::isPrimaryKey)
                .toList();
        if (pks.size() != 2) {
            return false;
        }
        
        String fkCol1 = fks.get(0).getSourceColumn();
        String fkCol2 = fks.get(1).getSourceColumn();
        
        return pks.stream().allMatch(pk -> 
            pk.getColumnName().equals(fkCol1) || pk.getColumnName().equals(fkCol2));
    }

    private String toPascalCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) return snakeCase;
        StringBuilder result = new StringBuilder();
        for (String part : snakeCase.split("_")) {
            if(part.isEmpty()) continue;
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return result.toString();
    }

    private String toCamelCase(String snakeCase) {
        if (snakeCase == null || snakeCase.isEmpty()) return snakeCase;
        String pascal = toPascalCase(snakeCase);
        return Character.toLowerCase(pascal.charAt(0)) + pascal.substring(1);
    }

    private String fromClassName(String className) {
        if (className == null || className.isEmpty()) return className;
        return className.replaceAll("(?<!^)([A-Z])", "_$1").toLowerCase();
    }

    private String mapSqlTypeToJavaType(String sqlTypeName) {
        if(sqlTypeName == null) return "Object";
        
        switch (sqlTypeName.toUpperCase()) {
            case "VARCHAR":
            case "TEXT":
            case "CHAR":
            case "LONGTEXT":
                return "String";
            case "INT":
            case "INTEGER":
            case "SMALLINT":
                return "Integer";
            case "BIGINT":
                return "Long";
            case "DECIMAL":
            case "NUMERIC":
                return "java.math.BigDecimal";
            case "DATE":
                return "java.time.LocalDate";
            case "DATETIME":
            case "TIMESTAMP":
                return "java.time.LocalDateTime";
            case "TIME":
                return "java.time.LocalTime";
            case "BIT":
            case "BOOLEAN":
            case "TINYINT(1)":
                return "boolean";
            case "DOUBLE":
                return "Double";
            case "FLOAT":
                return "Float";
            case "BLOB":
            case "BINARY":
            case "VARBINARY":
            case "LONGBLOB":
                return "byte[]";
            default:
                return "Object";
        }
    }
}