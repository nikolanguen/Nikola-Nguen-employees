package com.example.sirmatask.service;

import com.example.sirmatask.data.dto.EmployeeProjectRecord;
import com.example.sirmatask.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CsvStreamingServiceTest {

    @Mock
    private DateParser dateParser;

    private CsvStreamingService csvService;

    @BeforeEach
    void setUp() {
        csvService = new CsvStreamingService(dateParser);
    }

    @Test
    void stream_ShouldParseValidCsv_AndSkipHeader() {
        // Arrange
        String csvContent = """
                EmpID, ProjectID, DateFrom, DateTo
                101, 10, 2020-01-01, 2020-01-05
                """;
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        LocalDate dateFrom = LocalDate.of(2020, 1, 1);
        LocalDate dateTo = LocalDate.of(2020, 1, 5);

        when(dateParser.parse(anyString())).thenReturn(dateFrom, dateTo);

        // Act
        try (Stream<EmployeeProjectRecord> stream = csvService.stream(file)) {
            List<EmployeeProjectRecord> records = stream.toList();

            // Assert
            assertEquals(1, records.size(), "Should skip the header and parse 1 record");
            assertEquals(101L, records.getFirst().empId());
            assertEquals(10L, records.getFirst().projectId());
            verify(dateParser, times(2)).parse(anyString());
        }
    }

    @Test
    void stream_ShouldThrowException_WhenLineIsIncomplete() {
        // Arrange
        String csvContent = "101, 10, 2020-01-01";
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        // Act & Assert
        try (Stream<EmployeeProjectRecord> stream = csvService.stream(file)) {
            assertThrows(BusinessException.class, stream::toList,
                    "Should throw BusinessException when columns are missing");
        }
    }

    @Test
    void stream_ShouldHandleEmptyLines() {
        // Arrange
        String csvContent = "\n\n1, 2, 2020-01-01, NULL\n\n";
        MockMultipartFile file = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());

        when(dateParser.parse(anyString())).thenReturn(LocalDate.now());

        // Act
        try (Stream<EmployeeProjectRecord> stream = csvService.stream(file)) {
            long count = stream.count();
            assertEquals(1, count, "Should ignore empty lines and return only valid data");
        }
    }
}