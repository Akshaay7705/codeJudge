package com.codejudge.submission.kafka;

import com.codejudge.submission.dto.SubmissionEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubmissionProducer {

    private final KafkaTemplate<String, SubmissionEvent> kafkaTemplate;

    @Value("${kafka.topic.submissions}")
    private String submissionsTopic;

    /**
     * Publish a submission event to Kafka for the Execution Service to consume.
     */
    public void sendSubmission(SubmissionEvent event) {
        log.info("📤 Publishing submission event: submissionId={}, problemId={}, language={}",
                event.getSubmissionId(), event.getProblemId(), event.getLanguage());

        kafkaTemplate.send(submissionsTopic, String.valueOf(event.getSubmissionId()), event);
    }
}
