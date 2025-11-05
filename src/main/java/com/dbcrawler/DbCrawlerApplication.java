package com.dbcrawler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import com.dbcrawler.config.DatabaseConfig;

@SpringBootApplication
@EnableConfigurationProperties(DatabaseConfig.class)
public class DbCrawlerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DbCrawlerApplication.class, args);
    }
}
