package com.codejudge.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event published to Kafka when a new submission is created.
 * Consumed by the Execution Service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmissionEvent implements Serializable {

    private Long submissionId;
    private Long userId;
    private Long problemId;
    private String language;
    private String code;
}
