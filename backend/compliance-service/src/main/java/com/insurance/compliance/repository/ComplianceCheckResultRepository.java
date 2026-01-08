package com.insurance.compliance.repository;

import com.insurance.compliance.entity.ComplianceCheckResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 合规检查结果详情Repository
 */
@Repository
public interface ComplianceCheckResultRepository extends JpaRepository<ComplianceCheckResultEntity, Long> {

    /**
     * 根据任务ID查询所有检查结果
     */
    List<ComplianceCheckResultEntity> findByTaskId(String taskId);

    /**
     * 根据任务ID和规则编码查询
     */
    List<ComplianceCheckResultEntity> findByTaskIdAndRuleCode(String taskId, String ruleCode);

    /**
     * 根据任务ID删除所有检查结果
     */
    void deleteByTaskId(String taskId);
}

