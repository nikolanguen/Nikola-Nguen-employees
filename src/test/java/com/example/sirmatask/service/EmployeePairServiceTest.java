package com.example.sirmatask.service;

import com.example.sirmatask.data.dto.EmployeePair;
import com.example.sirmatask.data.dto.EmployeeProjectRecord;
import com.example.sirmatask.data.dto.ProjectOverlapResult;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeePairServiceTest {

    private EmployeePairService pairService;

    @BeforeEach
    void setUp() {
        pairService = new EmployeePairService();
    }

    @Test
    void compute_ShouldCalculateCorrectOverlaps_AcrossMultipleProjects() {
        // Arrange
        Stream<EmployeeProjectRecord> stream = getEmployeeProjectRecordStream();

        // Act
        List<ProjectOverlapResult> results = pairService.compute(stream);

        // Assert
        assertEquals(2, results.size(), "Should find two project overlaps");

        // Check Project 10 overlap (Jan 5 to Jan 10 = 5 days)
        assertTrue(results.stream().anyMatch(r -> r.projectId() == 10 && r.daysWorked() == 5));

        // Check Project 20 overlap (Jan 1 to Jan 5 = 4 days)
        assertTrue(results.stream().anyMatch(r -> r.projectId() == 20 && r.daysWorked() == 4));
    }

    @Test
    void findLongestWorkingPair_ShouldSumOverlaps_AndIdentifyWinner() {
        // Arrange
        ProjectOverlapResult overlap1 = new ProjectOverlapResult(1, 2, 10, 10);
        ProjectOverlapResult overlap2 = new ProjectOverlapResult(1, 2, 20, 20);
        ProjectOverlapResult overlap3 = new ProjectOverlapResult(3, 4, 10, 25);

        List<ProjectOverlapResult> results = List.of(overlap1, overlap2, overlap3);

        // Act
        Optional<Map.Entry<EmployeePair, Long>> winner = pairService.findLongestWorkingPair(results);

        // Assert
        assertTrue(winner.isPresent());
        assertEquals(new EmployeePair(1, 2), winner.get().getKey(), "Pair 1-2 should win (30 days total)");
        assertEquals(30L, winner.get().getValue());
    }

    @Test
    void compute_ShouldHandleNonOverlappingPeriods() {
        // Arrange: One ends Jan 10, next starts Jan 11
        EmployeeProjectRecord rec1 = new EmployeeProjectRecord(1, 10, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 10));
        EmployeeProjectRecord rec2 = new EmployeeProjectRecord(2, 10, LocalDate.of(2020, 1, 11), LocalDate.of(2020, 1, 20));

        // Act
        List<ProjectOverlapResult> results = pairService.compute(Stream.of(rec1, rec2));

        // Assert
        assertTrue(results.isEmpty(), "Should find no overlap for contiguous but non-overlapping dates");
    }

    private static @NonNull Stream<EmployeeProjectRecord> getEmployeeProjectRecordStream() {
        EmployeeProjectRecord rec1 = new EmployeeProjectRecord(1, 10, LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 10));
        EmployeeProjectRecord rec2 = new EmployeeProjectRecord(2, 10, LocalDate.of(2020, 1, 5), LocalDate.of(2020, 1, 15));

        EmployeeProjectRecord rec3 = new EmployeeProjectRecord(1, 20, LocalDate.of(2021, 1, 1), LocalDate.of(2021, 1, 10));
        EmployeeProjectRecord rec4 = new EmployeeProjectRecord(2, 20, LocalDate.of(2021, 1, 1), LocalDate.of(2021, 1, 5));

        return Stream.of(rec1, rec2, rec3, rec4);
    }

}