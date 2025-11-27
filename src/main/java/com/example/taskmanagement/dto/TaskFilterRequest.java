package com.example.taskmanagement.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Task filter and pagination request")
public class TaskFilterRequest {

    @Schema(description = "Page number (0-indexed)", example = "0")
    @JsonProperty("page")
    private Integer page = 0;

    @Schema(description = "Page size", example = "10")
    @JsonProperty("pageSize")
    private Integer pageSize = 10;

    @Schema(description = "Status filter: PENDING or COMPLETED", example = "PENDING")
    @JsonProperty("status")
    private String status; // PENDING, COMPLETED, or null for all

    @Schema(description = "Sort by field: CREATED_DATE or DUE_DATE", example = "CREATED_DATE")
    @JsonProperty("sortBy")
    private String sortBy = "CREATED_DATE";

    @Schema(description = "Sort direction: ASC or DESC", example = "DESC")
    @JsonProperty("sortDirection")
    private String sortDirection = "DESC";

    public TaskFilterRequest() {}

    public TaskFilterRequest(Integer page, Integer pageSize, String status, String sortBy, String sortDirection) {
        this.page = page != null ? page : 0;
        this.pageSize = pageSize != null ? pageSize : 10;
        this.status = status;
        this.sortBy = sortBy != null ? sortBy : "CREATED_DATE";
        this.sortDirection = sortDirection != null ? sortDirection : "DESC";
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page != null ? page : 0;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize != null ? pageSize : 10;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy != null ? sortBy : "CREATED_DATE";
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(String sortDirection) {
        this.sortDirection = sortDirection != null ? sortDirection : "DESC";
    }
}
