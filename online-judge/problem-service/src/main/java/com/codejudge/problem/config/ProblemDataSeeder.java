package com.codejudge.problem.config;

import com.codejudge.problem.entity.Difficulty;
import com.codejudge.problem.entity.Problem;
import com.codejudge.problem.entity.TestCase;
import com.codejudge.problem.repository.ProblemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds sample programming problems on first startup.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ProblemDataSeeder implements CommandLineRunner {

    private final ProblemRepository problemRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (problemRepository.count() > 0) {
            log.info("Problems already seeded, skipping.");
            return;
        }

        // ── Problem 1: Two Sum ──
        Problem twoSum = Problem.builder()
                .title("Two Sum")
                .description("Given an array of integers `nums` and an integer `target`, return the indices of the two numbers that add up to `target`.\n\nYou may assume that each input has exactly one solution, and you may not use the same element twice.\n\nPrint the two indices separated by a space (smaller index first).")
                .difficulty(Difficulty.EASY)
                .inputFormat("First line: space-separated integers (the array)\nSecond line: the target integer")
                .outputFormat("Two space-separated indices")
                .constraints("2 <= nums.length <= 10^4\n-10^9 <= nums[i] <= 10^9")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(twoSum, List.of(
                tc("2 7 11 15\n9", "0 1", false),
                tc("3 2 4\n6", "1 2", false),
                tc("3 3\n6", "0 1", true),
                tc("1 5 3 7 2\n9", "3 4", true)
        ));
        problemRepository.save(twoSum);

        // ── Problem 2: FizzBuzz ──
        Problem fizzBuzz = Problem.builder()
                .title("FizzBuzz")
                .description("Given an integer `n`, print each number from 1 to n on a new line. But for multiples of 3, print `Fizz` instead; for multiples of 5, print `Buzz`; and for multiples of both 3 and 5, print `FizzBuzz`.")
                .difficulty(Difficulty.EASY)
                .inputFormat("A single integer n")
                .outputFormat("n lines of output, each either the number, Fizz, Buzz, or FizzBuzz")
                .constraints("1 <= n <= 10^5")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(fizzBuzz, List.of(
                tc("5", "1\n2\nFizz\n4\nBuzz", false),
                tc("15", "1\n2\nFizz\n4\nBuzz\nFizz\n7\n8\nFizz\nBuzz\n11\nFizz\n13\n14\nFizzBuzz", false),
                tc("1", "1", true),
                tc("3", "1\n2\nFizz", true)
        ));
        problemRepository.save(fizzBuzz);

        // ── Problem 3: Palindrome Check ──
        Problem palindrome = Problem.builder()
                .title("Palindrome Check")
                .description("Given a string, determine if it is a palindrome. Consider only alphanumeric characters and ignore cases.\n\nPrint `true` if it is a palindrome, `false` otherwise.")
                .difficulty(Difficulty.EASY)
                .inputFormat("A single string")
                .outputFormat("true or false")
                .constraints("1 <= s.length <= 2 * 10^5")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(palindrome, List.of(
                tc("racecar", "true", false),
                tc("hello", "false", false),
                tc("A man a plan a canal Panama", "true", true),
                tc("a", "true", true)
        ));
        problemRepository.save(palindrome);

        // ── Problem 4: Reverse Linked List (simulated with array) ──
        Problem reverseArray = Problem.builder()
                .title("Reverse Array")
                .description("Given an array of integers, reverse the array in-place and print the result.\n\nPrint the reversed array as space-separated integers.")
                .difficulty(Difficulty.EASY)
                .inputFormat("Space-separated integers")
                .outputFormat("Space-separated integers (reversed)")
                .constraints("1 <= arr.length <= 10^5")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(reverseArray, List.of(
                tc("1 2 3 4 5", "5 4 3 2 1", false),
                tc("10 20", "20 10", false),
                tc("42", "42", true),
                tc("1 1 1 1", "1 1 1 1", true)
        ));
        problemRepository.save(reverseArray);

        // ── Problem 5: Maximum Subarray ──
        Problem maxSubarray = Problem.builder()
                .title("Maximum Subarray Sum")
                .description("Given an integer array, find the contiguous subarray (containing at least one number) which has the largest sum and print that sum.\n\nUse Kadane's Algorithm for optimal performance.")
                .difficulty(Difficulty.MEDIUM)
                .inputFormat("Space-separated integers")
                .outputFormat("A single integer — the maximum subarray sum")
                .constraints("-10^5 <= nums[i] <= 10^5\n1 <= nums.length <= 10^5")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(maxSubarray, List.of(
                tc("-2 1 -3 4 -1 2 1 -5 4", "6", false),
                tc("1", "1", false),
                tc("5 4 -1 7 8", "23", true),
                tc("-1 -2 -3", "-1", true)
        ));
        problemRepository.save(maxSubarray);

        // ── Problem 6: Valid Parentheses ──
        Problem validParens = Problem.builder()
                .title("Valid Parentheses")
                .description("Given a string containing just the characters `(`, `)`, `{`, `}`, `[` and `]`, determine if the input string is valid.\n\nA string is valid if:\n1. Open brackets are closed by the same type of brackets.\n2. Open brackets are closed in the correct order.\n\nPrint `true` or `false`.")
                .difficulty(Difficulty.MEDIUM)
                .inputFormat("A single string of brackets")
                .outputFormat("true or false")
                .constraints("1 <= s.length <= 10^4")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(validParens, List.of(
                tc("()", "true", false),
                tc("()[]{}", "true", false),
                tc("(]", "false", false),
                tc("([)]", "false", true),
                tc("{[]}", "true", true)
        ));
        problemRepository.save(validParens);

        // ── Problem 7: Binary Search ──
        Problem binarySearch = Problem.builder()
                .title("Binary Search")
                .description("Given a sorted array of integers and a target value, return the index of the target if found. If not found, return -1.")
                .difficulty(Difficulty.MEDIUM)
                .inputFormat("First line: space-separated sorted integers\nSecond line: target integer")
                .outputFormat("Index of target or -1")
                .constraints("1 <= nums.length <= 10^4\n-10^4 <= nums[i], target <= 10^4")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(binarySearch, List.of(
                tc("-1 0 3 5 9 12\n9", "4", false),
                tc("-1 0 3 5 9 12\n2", "-1", false),
                tc("5\n5", "0", true),
                tc("1 2 3 4 5 6 7 8 9 10\n7", "6", true)
        ));
        problemRepository.save(binarySearch);

        // ── Problem 8: Longest Common Subsequence ──
        Problem lcs = Problem.builder()
                .title("Longest Common Subsequence")
                .description("Given two strings, find the length of their longest common subsequence (LCS).\n\nA subsequence is a sequence that can be derived from another sequence by deleting some or no elements without changing the order of the remaining elements.")
                .difficulty(Difficulty.HARD)
                .inputFormat("First line: string s1\nSecond line: string s2")
                .outputFormat("A single integer — the length of the LCS")
                .constraints("1 <= s1.length, s2.length <= 1000")
                .timeLimitMs(2000)
                .memoryLimitMb(256)
                .build();
        addTestCases(lcs, List.of(
                tc("abcde\nace", "3", false),
                tc("abc\nabc", "3", false),
                tc("abc\ndef", "0", true),
                tc("abcdefghij\nacegik", "5", true)
        ));
        problemRepository.save(lcs);

        log.info("✅ Seeded {} sample problems with test cases", 8);
    }

    private void addTestCases(Problem problem, List<TestCase> testCases) {
        testCases.forEach(tc -> {
            tc.setProblem(problem);
            problem.getTestCases().add(tc);
        });
    }

    private TestCase tc(String input, String expectedOutput, boolean hidden) {
        return TestCase.builder()
                .input(input)
                .expectedOutput(expectedOutput)
                .isHidden(hidden)
                .build();
    }
}
