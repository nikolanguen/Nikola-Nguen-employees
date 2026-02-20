package com.example.sirmatask.service;

import com.example.sirmatask.data.dto.EmployeePair;
import com.example.sirmatask.data.dto.ProjectOverlapResult;
import com.example.sirmatask.data.response.LongestPairResponse;
import com.example.sirmatask.exception.BusinessException;
import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeAnalysisServiceTest {

    @Mock
    private CsvStreamingService csvService;

    @Mock
    private EmployeePairService pairService;

    @Mock
    private Cache<String, LongestPairResponse> cache;

    private EmployeeAnalysisService analysisService;
    private MockMultipartFile mockFile;

    @BeforeEach
    void setUp() {
        analysisService = new EmployeeAnalysisService(csvService, pairService, cache);
        mockFile = new MockMultipartFile("file", "test.csv", "text/csv", "test data".getBytes());
    }

    @Test
    void analyze_WhenCacheHit_ShouldReturnCachedResult() {
        // Arrange
        LongestPairResponse cachedResponse = new LongestPairResponse(1, 2, 100, List.of());
        when(cache.getIfPresent(anyString())).thenReturn(cachedResponse);

        // Act
        LongestPairResponse result = analysisService.analyze(mockFile);

        // Assert
        assertEquals(cachedResponse, result);
        verifyNoInteractions(csvService, pairService); // Ensure no heavy work was done
    }

    @Test
    void analyze_WhenCacheMiss_ShouldComputeAndStoreInCache() {
        // Arrange
        when(cache.getIfPresent(anyString())).thenReturn(null);

        ProjectOverlapResult overlap = new ProjectOverlapResult(1, 2, 10, 50);
        List<ProjectOverlapResult> allDetails = List.of(overlap);
        EmployeePair pair = new EmployeePair(1, 2);
        Map.Entry<EmployeePair, Long> bestEntry = new AbstractMap.SimpleEntry<>(pair, 50L);

        when(csvService.stream(any())).thenReturn(Stream.empty());
        when(pairService.compute(any())).thenReturn(allDetails);
        when(pairService.findLongestWorkingPair(any())).thenReturn(Optional.of(bestEntry));

        // Act
        LongestPairResponse result = analysisService.analyze(mockFile);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.emp1());
        assertEquals(50, result.totalDays());
        verify(cache).put(anyString(), any(LongestPairResponse.class)); // Verify result was cached
    }

    @Test
    void analyze_WhenNoOverlap_ShouldThrowBusinessException() {
        // Arrange
        when(cache.getIfPresent(anyString())).thenReturn(null);
        when(csvService.stream(any())).thenReturn(Stream.empty());
        when(pairService.compute(any())).thenReturn(List.of());
        when(pairService.findLongestWorkingPair(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(BusinessException.class, () -> analysisService.analyze(mockFile));
    }
}