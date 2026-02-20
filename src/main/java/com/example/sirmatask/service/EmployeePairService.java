package com.example.sirmatask.service;


import com.example.sirmatask.data.dto.EmployeePair;
import com.example.sirmatask.data.dto.EmployeeProjectRecord;
import com.example.sirmatask.data.dto.ProjectOverlapResult;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service to identify pairs of employees who worked together.
 * Uses Virtual Threads for efficient parallel processing of projects.
 */
@Service
public class EmployeePairService {

    /**
     * Utility to find the specific pair with the maximum total days across all projects.
     */
    public Optional<Map.Entry<EmployeePair, Long>> findLongestWorkingPair(List<ProjectOverlapResult> results) {
        return results.stream()
                .collect(Collectors.groupingBy(
                        res -> new EmployeePair(res.emp1(), res.emp2()),
                        Collectors.summingLong(ProjectOverlapResult::daysWorked)
                ))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue());
    }

    /**
     * Computes all project overlaps and identifies the pair with the longest total overlap.
     */
    public List<ProjectOverlapResult> compute(Stream<EmployeeProjectRecord> stream) {
        // Group records by ProjectID to isolate computation per project
        Map<Long, List<EmployeeProjectRecord>> byProject = stream
                .collect(Collectors.groupingBy(EmployeeProjectRecord::projectId));

        List<ProjectOverlapResult> allOverlaps = Collections.synchronizedList(new ArrayList<>());

        // Use Virtual Threads for concurrent project processing
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> futures = byProject.entrySet().stream()
                    .map(entry -> CompletableFuture.runAsync(() ->
                            processProject(entry.getKey(), entry.getValue(), allOverlaps), executor))
                    .toList();

            // Wait for all project tasks to complete
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }

        return allOverlaps;
    }

    /**
     * Efficiently calculates overlaps within a single project using a sweep-line style approach.
     */
    private void processProject(Long projectId,
                                List<EmployeeProjectRecord> records,
                                List<ProjectOverlapResult> results) {

        // 1. Sort by start date to ensure linear processing
        records.sort(Comparator.comparing(EmployeeProjectRecord::dateFrom));

        // Use a Deque to maintain "active" employees currently working on the project
        Deque<EmployeeProjectRecord> active = new ArrayDeque<>();

        for (var current : records) {
            // 2. Remove employees whose DateTo is before the current employee's DateFrom (no overlap possible)
            while (!active.isEmpty() && active.peekFirst().dateTo().isBefore(current.dateFrom())) {
                active.pollFirst();
            }

            // 3. Compare current employee with all remaining active employees (confirmed overlap)
            for (var other : active) {
                long days = calculateOverlap(current, other);
                if (days > 0) {
                    // Create normalized pair to ensure (Emp1, Emp2) is same as (Emp2, Emp1)
                    EmployeePair pair = new EmployeePair(current.empId(), other.empId());

                    results.add(new ProjectOverlapResult(pair.emp1(), pair.emp2(), projectId, days));
                }
            }
            active.addLast(current);
        }
    }

    private long calculateOverlap(EmployeeProjectRecord r1, EmployeeProjectRecord r2) {
        LocalDate start = r1.dateFrom().isAfter(r2.dateFrom()) ? r1.dateFrom() : r2.dateFrom();
        LocalDate end = r1.dateTo().isBefore(r2.dateTo()) ? r1.dateTo() : r2.dateTo();

        return (start.isAfter(end)) ? 0 : ChronoUnit.DAYS.between(start, end);
    }

}