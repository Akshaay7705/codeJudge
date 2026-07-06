package com.codejudge.submission.kafka;

import com.codejudge.submission.dto.ExecutionResultEvent;
import com.codejudge.submission.entity.Submission;
import com.codejudge.submission.entity.SubmissionStatus;
import com.codejudge.submission.repository.SubmissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResultConsumer {

    private final SubmissionRepository submissionRepository;

    /**
     * Consume execution results from Kafka and update the submission record.
     */
    @KafkaListener(topics = "${kafka.topic.results}", groupId = "submission-service-group")
    @Transactional
    public void consumeResult(ExecutionResultEvent event) {
        log.info("📥 Received execution result: submissionId={}, status={}",
                event.getSubmissionId(), event.getStatus());

        Submission submission = submissionRepository.findById(event.getSubmissionId())
                .orElse(null);

        if (submission == null) {
            log.error("Submission not found: {}", event.getSubmissionId());
            return;
        }

        submission.setStatus(SubmissionStatus.valueOf(event.getStatus()));
        submission.setRuntimeMs(event.getRuntimeMs());
        submission.setMemoryKb(event.getMemoryKb());
        submission.setOutput(event.getOutput());
        submission.setErrorMessage(event.getErrorMessage());
        submission.setTestCasesPassed(event.getTestCasesPassed());
        submission.setTotalTestCases(event.getTotalTestCases());

        submissionRepository.save(submission);
        log.info("✅ Submission {} updated to status: {}", event.getSubmissionId(), event.getStatus());
    }
}
