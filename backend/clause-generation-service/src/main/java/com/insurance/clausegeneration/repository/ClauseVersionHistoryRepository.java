package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.ClauseVersionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClauseVersionHistoryRepository extends JpaRepository<ClauseVersionHistory, Long> {
    
    List<ClauseVersionHistory> findByClauseIdOrderByChangeTimeDesc(String clauseId);
    
    ClauseVersionHistory findByClauseIdAndVersion(String clauseId, String version);
}

