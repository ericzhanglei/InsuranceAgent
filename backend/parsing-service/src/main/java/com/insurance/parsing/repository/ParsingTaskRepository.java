package com.insurance.parsing.repository;

import com.insurance.parsing.entity.ParsingTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 解析任务Repository
 */
@Repository
public interface ParsingTaskRepository extends JpaRepository<ParsingTask, Long> {

    /**
     * 根据任务ID查询
     */
    Optional<ParsingTask> findByTaskId(String taskId);

    /**
     * 根据状态查询
     */
    Page<ParsingTask> findByTaskStatus(String taskStatus, Pageable pageable);
}


