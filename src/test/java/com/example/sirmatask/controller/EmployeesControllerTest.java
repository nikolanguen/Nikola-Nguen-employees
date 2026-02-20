package com.example.sirmatask.controller;

import com.example.sirmatask.data.response.LongestPairResponse;
import com.example.sirmatask.service.EmployeeAnalysisService;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static com.example.sirmatask.constant.Endpoints.EMPLOYEES;
import static com.example.sirmatask.constant.Endpoints.UPLOAD;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeesController.class)
class EmployeesControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeAnalysisService employeeAnalysisService;

    @MockitoBean
    private Cache<String, LongestPairResponse> cache;

    @Test
    void uploadFile_ShouldReturnOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.csv",
                MediaType.TEXT_PLAIN_VALUE,
                "1, 10, 2020-01-01, 2020-01-05".getBytes()
        );

        LongestPairResponse response = new LongestPairResponse(1L, 2L, 100L, List.of());
        when(employeeAnalysisService.analyze(any())).thenReturn(response);

        mockMvc.perform(multipart(EMPLOYEES + UPLOAD).file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emp1").value(1))
                .andExpect(jsonPath("$.totalDays").value(100));
    }

}