package com.codejudge.execution.kafka;

import com.codejudge.execution.dto.ExecutionResultEvent;
import com.codejudge.execution.dto.SubmissionEvent;
import com.codejudge.execution.service.CodeRunnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SubmissionConsumer {

    private final CodeRunnerService codeRunnerService;
    private final ResultProducer resultProducer;

    @KafkaListener(topics = "${kafka.topic.submissions}", groupId = "execution-service-group")
    public void consumeSubmission(SubmissionEvent event) {
        log.info("📥 Received submission: id={}, problem={}, language={}",
                event.getSubmissionId(), event.getProblemId(), event.getLanguage());

        ExecutionResultEvent result = codeRunnerService.runSubmission(event);

        log.info("📤 Publishing result: submissionId={}, status={}",
                result.getSubmissionId(), result.getStatus());

        resultProducer.sendResult(result);
    }
}
