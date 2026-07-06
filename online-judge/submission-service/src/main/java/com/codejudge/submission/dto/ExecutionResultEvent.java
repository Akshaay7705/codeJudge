package com.codejudge.submission.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Event received from Kafka with execution results.
 * Published by the Execution Service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionResultEvent implements Serializable {

    private Long submissionId;
    private Long userId;
    private Long problemId;
    private String status;
    private Long runtimeMs;
    private Long memoryKb;
    private String output;
    private String errorMessage;
    private Integer testCasesPassed;
    private Integer totalTestCases;
}
