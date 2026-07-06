package com.codejudge.leaderboard.service;

import com.codejudge.leaderboard.dto.LeaderboardEntryResponse;
import com.codejudge.leaderboard.entity.LeaderboardEntry;
import com.codejudge.leaderboard.repository.LeaderboardRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String LEADERBOARD_CACHE_KEY = "leaderboard:top50";

    @Value("${leaderboard.cache-ttl-seconds:60}")
    private int cacheTtlSeconds;

    /**
     * Get top 50 leaderboard — from Redis cache if available, else from DB.
     */
    public List<LeaderboardEntryResponse> getTopLeaderboard() {
        try {
            // Try cache first
            String cached = redisTemplate.opsForValue().get(LEADERBOARD_CACHE_KEY);
            if (cached != null) {
                log.debug("Leaderboard cache HIT");
                return objectMapper.readValue(cached, new TypeReference<List<LeaderboardEntryResponse>>() {});
            }
        } catch (Exception e) {
            log.warn("Redis cache read failed: {}", e.getMessage());
        }

        log.debug("Leaderboard cache MISS — fetching from DB");
        List<LeaderboardEntry> entries = leaderboardRepository
                .findTop50ByOrderByProblemsSolvedDescAccuracyDescAvgRuntimeAsc();

        AtomicInteger rank = new AtomicInteger(1);
        List<LeaderboardEntryResponse> responses = entries.stream()
                .map(entry -> toResponse(entry, rank.getAndIncrement()))
                .toList();

        // Cache the result
        try {
            String json = objectMapper.writeValueAsString(responses);
            redisTemplate.opsForValue().set(LEADERBOARD_CACHE_KEY, json, Duration.ofSeconds(cacheTtlSeconds));
            log.debug("Leaderboard cached with TTL={}s", cacheTtlSeconds);
        } catch (Exception e) {
            log.warn("Redis cache write failed: {}", e.getMessage());
        }

        return responses;
    }

    /**
     * Get leaderboard entry for a specific user.
     */
    public LeaderboardEntryResponse getUserRanking(Long userId) {
        LeaderboardEntry entry = leaderboardRepository.findByUserId(userId)
                .orElse(LeaderboardEntry.builder()
                        .userId(userId)
                        .problemsSolved(0)
                        .totalSubmissions(0)
                        .accuracy(0.0)
                        .avgRuntime(0.0)
                        .build());

        // Calculate rank
        List<LeaderboardEntry> all = leaderboardRepository
                .findTop50ByOrderByProblemsSolvedDescAccuracyDescAvgRuntimeAsc();
        int rank = 1;
        for (LeaderboardEntry e : all) {
            if (e.getUserId().equals(userId)) break;
            rank++;
        }

        return toResponse(entry, rank);
    }

    /**
     * Update user score after an execution result.
     */
    @Transactional
    public void updateScore(Long userId, Long problemId, String status, Long runtimeMs) {
        LeaderboardEntry entry = leaderboardRepository.findByUserId(userId)
                .orElse(LeaderboardEntry.builder()
                        .userId(userId)
                        .username("user_" + userId)
                        .problemsSolved(0)
                        .totalSubmissions(0)
                        .accuracy(0.0)
                        .avgRuntime(0.0)
                        .totalRuntime(0L)
                        .build());

        entry.setTotalSubmissions(entry.getTotalSubmissions() + 1);

        if ("ACCEPTED".equals(status)) {
            entry.setProblemsSolved(entry.getProblemsSolved() + 1);
            entry.setTotalRuntime(entry.getTotalRuntime() + (runtimeMs != null ? runtimeMs : 0));
            entry.setAvgRuntime(entry.getProblemsSolved() > 0
                    ? (double) entry.getTotalRuntime() / entry.getProblemsSolved()
                    : 0.0);
        }

        entry.setAccuracy(entry.getTotalSubmissions() > 0
                ? (double) entry.getProblemsSolved() / entry.getTotalSubmissions() * 100.0
                : 0.0);

        leaderboardRepository.save(entry);
        log.info("📊 Leaderboard updated for user {}: solved={}, accuracy={:.1f}%",
                userId, entry.getProblemsSolved(), entry.getAccuracy());

        // Invalidate cache
        try {
            redisTemplate.delete(LEADERBOARD_CACHE_KEY);
        } catch (Exception e) {
            log.warn("Failed to invalidate leaderboard cache: {}", e.getMessage());
        }
    }

    private LeaderboardEntryResponse toResponse(LeaderboardEntry entry, int rank) {
        return LeaderboardEntryResponse.builder()
                .rank(rank)
                .userId(entry.getUserId())
                .username(entry.getUsername())
                .problemsSolved(entry.getProblemsSolved())
                .totalSubmissions(entry.getTotalSubmissions())
                .accuracy(Math.round(entry.getAccuracy() * 10.0) / 10.0)
                .avgRuntime(Math.round(entry.getAvgRuntime() * 10.0) / 10.0)
                .build();
    }
}
