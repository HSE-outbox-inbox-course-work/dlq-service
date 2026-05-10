package com.dlq.dlq_service.repository;

import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.dlq.dlq_service.enumeration.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeadLetterRepository extends JpaRepository<DeadLetterMessageEntity, Long> {
    List<DeadLetterMessageEntity> findByStatus(Status status);
    List<DeadLetterMessageEntity>  findBySourceTopic(String sourceTopic);
}
