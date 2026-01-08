package com.insurance.compliance.repository;

import com.insurance.compliance.entity.ComplianceTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * 合规检查任务Repository
 */
@Repository
public interface ComplianceTaskRepository extends JpaRepository<ComplianceTask, Long> {

    /**
     * 根据任务ID查询
     */
    Optional<ComplianceTask> findByTaskId(String taskId);
}


