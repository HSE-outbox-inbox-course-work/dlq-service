package com.dlq.dlq_service.repository;

import com.dlq.dlq_service.entity.DeadLetterMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeadLetterRepository extends JpaRepository<DeadLetterMessage, Long> {
    List<DeadLetterMessage> findByStatus(String status);

    List<DeadLetterMessage>  findBySourceTopic(String sourceTopic);
}
