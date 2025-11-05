package com.dbcrawler.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class TableModel {
    private String tableName;       
    private String className;
    private List<ColumnModel> columns = new ArrayList<>();
    private List<RelationshipModel> relationships = new ArrayList<>();
    private List<IndexModel> indexes = new ArrayList<>();
}