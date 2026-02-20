package com.example.sirmatask.data.dto;

public record EmployeePair(long emp1, long emp2) {

    public EmployeePair {
        if (emp1 > emp2) {
            long tmp = emp1;
            emp1 = emp2;
            emp2 = tmp;
        }
    }

}