package com.dbcrawler.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class IndexModel {
    private String indexName;
    private List<String> columnNames = new ArrayList<>();
    private boolean isUnique;
}
