package com.example.sirmatask.data.dto;

public record ProjectOverlapResult(
        long emp1,
        long emp2,
        long projectId,
        long daysWorked
) {
}