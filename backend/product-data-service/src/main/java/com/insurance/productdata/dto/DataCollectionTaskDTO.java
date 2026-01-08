package com.insurance.productdata.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 数据采集任务DTO
 */
@Data
public class DataCollectionTaskDTO {
    private String taskId;
    private String taskName;
    private String taskType;
    private String productType;
    private String dataSource;
    private String status;
    private Integer totalCount;
    private Integer successCount;
    private Integer failedCount;
    private String errorMessage;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
}

