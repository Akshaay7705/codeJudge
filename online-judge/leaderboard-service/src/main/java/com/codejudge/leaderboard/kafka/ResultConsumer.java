package com.codejudge.leaderboard.kafka;

import com.codejudge.leaderboard.dto.ExecutionResultEvent;
import com.codejudge.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResultConsumer {

    private final LeaderboardService leaderboardService;

    @KafkaListener(topics = "${kafka.topic.results}", groupId = "leaderboard-service-group")
    public void consumeResult(ExecutionResultEvent event) {
        log.info("📥 Leaderboard received result: userId={}, status={}",
                event.getUserId(), event.getStatus());

        leaderboardService.updateScore(
                event.getUserId(),
                event.getProblemId(),
                event.getStatus(),
                event.getRuntimeMs()
        );
    }
}
