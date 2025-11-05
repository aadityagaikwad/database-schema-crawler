package com.dbcrawler.model;

import lombok.Data;
@Data
public class ColumnModel {
    private String columnName;
    private String fieldName;
    private String sqlTypeName;
    private String javaType;
    private int length;
    private boolean isPrimaryKey;
    private boolean isForeignKey;
    private boolean isNullable;
}