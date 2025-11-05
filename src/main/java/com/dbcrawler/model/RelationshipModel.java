package com.dbcrawler.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RelationshipModel {
    private RelationshipTypes type;
    private String fieldName;
    private String targetClass;
    private String sourceColumn;
    private String targetColumn;
    private String joinTable;
}