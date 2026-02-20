package com.example.sirmatask.controller;

import com.example.sirmatask.data.response.LongestPairResponse;
import com.example.sirmatask.service.EmployeeAnalysisService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import static com.example.sirmatask.constant.Endpoints.EMPLOYEES;
import static com.example.sirmatask.constant.Endpoints.UPLOAD;

@RestController
@RequestMapping(EMPLOYEES)
public class EmployeesController {

    private final EmployeeAnalysisService service;

    public EmployeesController(EmployeeAnalysisService service) {
        this.service = service;
    }

    @PostMapping(UPLOAD)
    public ResponseEntity<LongestPairResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(service.analyze(file));
    }

}