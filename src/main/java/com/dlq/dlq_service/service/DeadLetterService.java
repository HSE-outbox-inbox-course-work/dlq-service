package com.dlq.dlq_service.service;

import com.dlq.dlq_service.dto.DeadLetterMessageDto;
import com.dlq.dlq_service.entity.DeadLetterMessageEntity;
import com.dlq.dlq_service.enumeration.Status;
import com.dlq.dlq_service.mapper.MessageMapper;
import com.dlq.dlq_service.repository.DeadLetterRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class DeadLetterService {
    private final MessageMapper messageMapper;
    private final DeadLetterRepository deadLetterRepository;

    public void saveMessageToDLQ(DeadLetterMessageDto message) {
        DeadLetterMessageEntity entity = messageMapper.toEntity(message);
        DeadLetterMessageEntity savedEntity = deadLetterRepository.save(entity);
        log.info("Message: {} saved", message);
    }

    public List<DeadLetterMessageDto> getAllMessages() {
        List<DeadLetterMessageEntity> deadLetterMessageEntities = deadLetterRepository.findAll();
        log.info("Messages: {}", deadLetterMessageEntities.size());
        return deadLetterMessageEntities.stream().map(messageMapper::toDto).toList();
    }

    public DeadLetterMessageDto getMessageById(Long id) {
        if (id == null || id < 0) {
            throw new IllegalArgumentException("Id should be > 0.");
        }
        DeadLetterMessageEntity deadLetterMessageEntity = deadLetterRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Dead Message with id = %d not found".formatted(id)));
        log.info("Message with id = {}", id);
        return messageMapper.toDto(deadLetterMessageEntity);
    }

    public List<DeadLetterMessageDto> getMessagesByStatus(String statusString) {
        Status status;
        try {
            status = Status.valueOf(statusString);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("%s is not valid status.".formatted(statusString));
        }
        List<DeadLetterMessageEntity> deadLetterMessageEntityList = deadLetterRepository.findByStatus(status);
        log.info("Messages with status = {}: {}", statusString, deadLetterMessageEntityList.size());
        return deadLetterMessageEntityList.stream().map(messageMapper::toDto).toList();
    }

    public List<DeadLetterMessageDto> getMessagesBySourceTopic(String sourceTopic) {
        List<DeadLetterMessageEntity> deadLetterMessageEntityList = deadLetterRepository.findBySourceTopic(sourceTopic);
        log.info("messages from sourceTopic = {}: {}", sourceTopic, deadLetterMessageEntityList.size());
        return deadLetterMessageEntityList.stream().map(messageMapper::toDto).toList();
    }
}
