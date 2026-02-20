package com.example.sirmatask.service;


import com.example.sirmatask.constant.Logs;
import com.example.sirmatask.data.dto.EmployeePair;
import com.example.sirmatask.data.dto.ProjectOverlapResult;
import com.example.sirmatask.data.response.LongestPairResponse;
import com.example.sirmatask.enums.ErrorCodes;
import com.example.sirmatask.exception.BusinessException;
import com.example.sirmatask.util.HashUtil;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static com.example.sirmatask.constant.Logs.CACHE_HIT;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeAnalysisService {

    private final CsvStreamingService csvService;
    private final EmployeePairService pairService;
    private final Cache<String, LongestPairResponse> cache;

    public LongestPairResponse analyze(MultipartFile file) {
        try {
            String hash = HashUtil.sha256(file.getInputStream());
            var cached = cache.getIfPresent(hash);

            if (cached != null) {
                log.info(CACHE_HIT, hash);
                return cached;
            }

            try (var stream = csvService.stream(file)) {
                // 1. Get all project overlaps
                List<ProjectOverlapResult> allDetails = pairService.compute(stream);

                // 2. Use the helper to find the "Winning" pair
                var bestEntry = pairService.findLongestWorkingPair(allDetails)
                        .orElseThrow(() -> new BusinessException(ErrorCodes.NO_OVERLAP_FOUND, Logs.NO_OVERLAP));

                EmployeePair bestPair = bestEntry.getKey();
                Long totalDays = bestEntry.getValue();

                // 3. Filter the details to show ONLY the projects shared by this specific pair (for the UI/DataGrid)
                var bestProjects = allDetails.stream()
                        .filter(p -> new EmployeePair(p.emp1(), p.emp2()).equals(bestPair))
                        .toList();

                LongestPairResponse response = new LongestPairResponse(
                        bestPair.emp1(),
                        bestPair.emp2(),
                        totalDays,
                        bestProjects
                );

                cache.put(hash, response);
                return response;
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error(Logs.FILE_PROCESSING_ERROR, e);
            throw new BusinessException(ErrorCodes.FILE_PROCESSING_ERROR, Logs.FILE_PROCESSING_ERROR, e);
        }
    }
}