package com.example.foodflow.service;

import com.example.foodflow.entity.OutboxEvent;
import com.example.foodflow.entity.enums.OutboxEventStatus;
import com.example.foodflow.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventService {

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedRate = 5000)
    @Transactional
    public void processOutboxEvents() {
        List<OutboxEvent> pendingEvents = outboxEventRepository.findByStatus(OutboxEventStatus.PENDING);

        for (OutboxEvent event : pendingEvents) {
            try {
                ProducerRecord<String, String> record = new ProducerRecord<>("orders", event.getPayload());

                if (event.getTenantId() != null) {
                    record.headers().add("X-Tenant-ID", event.getTenantId().getBytes());
                }

                kafkaTemplate.send(record);

                event.setStatus(OutboxEventStatus.COMPLETED);
                outboxEventRepository.save(event);

                log.info("ივენთი წარმატებით გაიგზავნა Kafka-ში. Tenant: {}", event.getTenantId());

            } catch (Exception e) {
                log.error("ვერ მოხერხდა ივენთის გაგზავნა Kafka-ში: {}", event.getId(), e);
                event.setStatus(OutboxEventStatus.FAILED);
                outboxEventRepository.save(event);
            }
        }
    }
}