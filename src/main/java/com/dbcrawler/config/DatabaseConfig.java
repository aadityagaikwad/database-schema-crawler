package com.dbcrawler.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
@ConfigurationProperties(prefix = "db")
@Data
public class DatabaseConfig {
    private String url;
    private String username;
    private String password;
    private String driverClassName;
}
