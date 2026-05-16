package com.dlq.dlq_service.repository;

import com.dlq.dlq_service.entity.TransferPayloadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransferPayloadRepository extends JpaRepository<TransferPayloadEntity, Long>  {

}
