package com.dbcrawler.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class SchemaModel {
    private String dbName;
    private List<TableModel> tables = new ArrayList<>();
}