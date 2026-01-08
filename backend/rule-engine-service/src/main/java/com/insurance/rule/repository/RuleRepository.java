package com.insurance.rule.repository;

import com.insurance.rule.entity.Rule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 规则Repository
 */
@Repository
public interface RuleRepository extends JpaRepository<Rule, Long> {

    /**
     * 根据规则编码查询
     */
    Optional<Rule> findByRuleCode(String ruleCode);

    /**
     * 根据状态查询
     */
    Page<Rule> findByStatus(String status, Pageable pageable);

    /**
     * 根据分类和状态查询
     */
    List<Rule> findByRuleCategoryAndStatus(String category, String status);
}


