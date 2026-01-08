package com.insurance.productdata.controller;

import com.insurance.productdata.dto.DataCollectionTaskDTO;
import com.insurance.productdata.dto.ProductImportRequest;
import com.insurance.productdata.entity.DataCollectionTask;
import com.insurance.productdata.repository.DataCollectionTaskRepository;
import com.insurance.productdata.service.DataCollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据采集控制器
 */
@RestController
@RequestMapping("/data-collection")
@RequiredArgsConstructor
@Slf4j
public class DataCollectionController {

    private final DataCollectionService dataCollectionService;
    private final DataCollectionTaskRepository taskRepository;

    /**
     * 创建数据采集任务（导入产品数据）
     */
    @PostMapping("/import")
    public ResponseEntity<DataCollectionTaskDTO> importProducts(@RequestBody ProductImportRequest request) {
        log.info("创建数据采集任务，产品类型: {}, 产品数量: {}", 
            request.getProductType(), 
            request.getProducts() != null ? request.getProducts().size() : 0);
        DataCollectionTaskDTO task = dataCollectionService.createCollectionTask(request);
        return ResponseEntity.ok(task);
    }

    /**
     * 获取数据采集任务状态
     */
    @GetMapping("/tasks/{taskId}")
    public ResponseEntity<DataCollectionTaskDTO> getTask(@PathVariable String taskId) {
        DataCollectionTaskDTO task = dataCollectionService.getTask(taskId);
        return ResponseEntity.ok(task);
    }

    /**
     * 获取数据采集任务列表
     */
    @GetMapping("/tasks")
    public ResponseEntity<List<DataCollectionTaskDTO>> getTasks(
        @RequestParam(required = false) String productType,
        @RequestParam(required = false) String status
    ) {
        try {
            List<DataCollectionTask> tasks;
            if (productType != null && status != null) {
                tasks = taskRepository.findByProductTypeAndStatus(productType, status, Pageable.unpaged()).getContent();
            } else if (productType != null) {
                tasks = taskRepository.findByProductType(productType, Pageable.unpaged()).getContent();
            } else if (status != null) {
                tasks = taskRepository.findByStatus(status, Pageable.unpaged()).getContent();
            } else {
                tasks = taskRepository.findAll();
            }
            
            List<DataCollectionTaskDTO> dtos = tasks.stream()
                .map(task -> {
                    DataCollectionTaskDTO dto = new DataCollectionTaskDTO();
                    dto.setTaskId(task.getTaskId());
                    dto.setTaskName(task.getTaskName());
                    dto.setTaskType(task.getTaskType());
                    dto.setProductType(task.getProductType());
                    dto.setDataSource(task.getDataSource());
                    dto.setStatus(task.getStatus());
                    dto.setTotalCount(task.getTotalCount());
                    dto.setSuccessCount(task.getSuccessCount());
                    dto.setFailedCount(task.getFailedCount());
                    dto.setErrorMessage(task.getErrorMessage());
                    dto.setStartTime(task.getStartTime());
                    dto.setEndTime(task.getEndTime());
                    dto.setCreateTime(task.getCreateTime());
                    return dto;
                })
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            log.error("获取数据采集任务列表失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
