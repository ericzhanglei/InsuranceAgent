package com.insurance.parsing.service;

import com.insurance.parsing.entity.ParsingTask;
import com.insurance.parsing.repository.ParsingTaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * 解析任务服务
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ParsingTaskService {

    private final ParsingTaskRepository parsingTaskRepository;

    /**
     * 创建解析任务
     */
    @Transactional
    public ParsingTask createTask(String fileName, String filePath, Long fileSize, String fileFormat, String parseType) {
        ParsingTask task = new ParsingTask();
        task.setTaskId(UUID.randomUUID().toString());
        task.setFileName(fileName);
        task.setFilePath(filePath);
        task.setFileSize(fileSize);
        task.setFileFormat(fileFormat);
        task.setParseType(parseType);
        task.setTaskStatus("PENDING");
        task.setStartTime(LocalDateTime.now());
        
        log.info("创建解析任务: {}", task.getTaskId());
        return parsingTaskRepository.save(task);
    }

    /**
     * 根据ID查询
     */
    public Optional<ParsingTask> findById(Long id) {
        return parsingTaskRepository.findById(id);
    }

    /**
     * 根据任务ID查询
     */
    public Optional<ParsingTask> findByTaskId(String taskId) {
        return parsingTaskRepository.findByTaskId(taskId);
    }

    /**
     * 分页查询
     */
    public Page<ParsingTask> findAll(Pageable pageable) {
        return parsingTaskRepository.findAll(pageable);
    }

    /**
     * 更新任务状态
     */
    @Transactional
    public ParsingTask updateStatus(String taskId, String status, String parsedContent, Double qualityScore) {
        Optional<ParsingTask> taskOpt = parsingTaskRepository.findByTaskId(taskId);
        if (taskOpt.isPresent()) {
            ParsingTask task = taskOpt.get();
            task.setTaskStatus(status);
            // 只有当 parsedContent 不为 null 时才更新
            if (parsedContent != null) {
                task.setParsedContent(parsedContent);
            }
            // 只有当 qualityScore 不为 null 时才更新
            if (qualityScore != null) {
                task.setQualityScore(qualityScore);
            }
            // 只有完成状态（SUCCESS/FAILED）才设置结束时间
            if ("SUCCESS".equals(status) || "FAILED".equals(status)) {
                task.setEndTime(LocalDateTime.now());
            }
            return parsingTaskRepository.save(task);
        }
        throw new RuntimeException("任务不存在: " + taskId);
    }

    /**
     * 更新任务错误信息
     */
    @Transactional
    public ParsingTask updateError(String taskId, String errorMessage) {
        Optional<ParsingTask> taskOpt = parsingTaskRepository.findByTaskId(taskId);
        if (taskOpt.isPresent()) {
            ParsingTask task = taskOpt.get();
            task.setTaskStatus("FAILED");
            task.setErrorMessage(errorMessage);
            task.setEndTime(LocalDateTime.now());
            return parsingTaskRepository.save(task);
        }
        throw new RuntimeException("任务不存在: " + taskId);
    }
}

