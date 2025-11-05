package com.dbcrawler.controller;

import com.dbcrawler.model.SchemaModel;
import com.dbcrawler.model.TableModel;
import com.dbcrawler.service.DatabaseCrawlerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/crawler")
@RequiredArgsConstructor
public class SchemaController {

    private final DatabaseCrawlerService crawlerService;

    @GetMapping("/schema")
    public ResponseEntity<?> getDatabaseSchema() {
        try {
            SchemaModel schema = crawlerService.crawl();
            return ResponseEntity.ok(schema);
        } catch (SQLException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                    .body("Failed to crawl database: " + e.getMessage());
        }
    }

    @GetMapping("/tables")
    public ResponseEntity<?> getAllTables() {
        try {
            SchemaModel schema = crawlerService.crawl();
            return ResponseEntity.ok(schema.getTables());
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to fetch tables: " + e.getMessage());
        }
    }

    @GetMapping("/tables/{tableName}")
    public ResponseEntity<?> getTableDetails(@PathVariable String tableName) {
        try {
            SchemaModel schema = crawlerService.crawl();
            TableModel table = schema.getTables().stream()
                    .filter(t -> t.getTableName().equalsIgnoreCase(tableName))
                    .findFirst()
                    .orElse(null);
            
            if (table == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(table);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to fetch table details: " + e.getMessage());
        }
    }

    @GetMapping("/metadata")
    public ResponseEntity<?> getDatabaseMetadata() {
        try {
            SchemaModel schema = crawlerService.crawl();
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("databaseName", schema.getDbName());
            metadata.put("tableCount", schema.getTables().size());
            metadata.put("totalColumns", schema.getTables().stream()
                    .mapToInt(t -> t.getColumns().size()).sum());
            metadata.put("totalRelationships", schema.getTables().stream()
                    .mapToInt(t -> t.getRelationships().size()).sum());
            return ResponseEntity.ok(metadata);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to fetch metadata: " + e.getMessage());
        }
    }
}