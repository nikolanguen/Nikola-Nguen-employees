package com.example.sirmatask.data.dto;

import java.time.LocalDate;

public record EmployeeProjectRecord(
        long empId,
        long projectId,
        LocalDate dateFrom,
        LocalDate dateTo
) {
}