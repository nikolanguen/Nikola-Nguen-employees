package com.example.sirmatask.data.response;

import com.example.sirmatask.data.dto.ProjectOverlapResult;

import java.util.List;

public record LongestPairResponse(
        long emp1,
        long emp2,
        long totalDays,
        List<ProjectOverlapResult> projects
) {
}