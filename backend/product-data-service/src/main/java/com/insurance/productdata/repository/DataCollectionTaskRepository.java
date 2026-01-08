package com.insurance.productdata.repository;

import com.insurance.productdata.entity.DataCollectionTask;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DataCollectionTaskRepository extends JpaRepository<DataCollectionTask, Long> {
    Optional<DataCollectionTask> findByTaskId(String taskId);
    
    Page<DataCollectionTask> findByProductType(String productType, Pageable pageable);
    
    Page<DataCollectionTask> findByStatus(String status, Pageable pageable);
    
    Page<DataCollectionTask> findByProductTypeAndStatus(String productType, String status, Pageable pageable);
}

