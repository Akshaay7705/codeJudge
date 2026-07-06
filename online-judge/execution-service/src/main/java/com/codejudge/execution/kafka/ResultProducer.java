package com.codejudge.execution.kafka;

import com.codejudge.execution.dto.ExecutionResultEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResultProducer {

    private final KafkaTemplate<String, ExecutionResultEvent> kafkaTemplate;

    @Value("${kafka.topic.results}")
    private String resultsTopic;

    public void sendResult(ExecutionResultEvent event) {
        kafkaTemplate.send(resultsTopic, String.valueOf(event.getSubmissionId()), event);
    }
}
