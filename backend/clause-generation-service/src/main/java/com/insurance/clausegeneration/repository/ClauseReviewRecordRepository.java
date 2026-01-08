package com.insurance.clausegeneration.repository;

import com.insurance.clausegeneration.entity.ClauseReviewRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClauseReviewRecordRepository extends JpaRepository<ClauseReviewRecord, Long> {
    
    List<ClauseReviewRecord> findByClauseIdOrderByReviewTimeDesc(String clauseId);
    
    List<ClauseReviewRecord> findByClauseIdAndReviewStage(String clauseId, String reviewStage);
}

