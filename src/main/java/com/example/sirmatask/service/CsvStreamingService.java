package com.example.sirmatask.service;

import com.example.sirmatask.constant.Logs;
import com.example.sirmatask.data.dto.EmployeeProjectRecord;
import com.example.sirmatask.enums.ErrorCodes;
import com.example.sirmatask.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class CsvStreamingService {

    private final DateParser parser;

    public Stream<EmployeeProjectRecord> stream(MultipartFile file) {
        try {
            log.info(Logs.CSV_STREAM_START,
                    file.getOriginalFilename());

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(file.getInputStream()));

            return reader.lines()
                    .filter(l -> !l.isBlank())
                    .filter(l -> Character.isDigit(l.trim().charAt(0)))
                    .map(this::parse)
                    .onClose(() -> {
                        try {
                            reader.close();
                        } catch (Exception ignored) {
                        }
                    });

        } catch (Exception e) {
            log.error(Logs.CSV_READ_ERROR, e);
            throw new BusinessException(ErrorCodes.CSV_READ_ERROR, Logs.CSV_READ_ERROR, e);
        }
    }

    private EmployeeProjectRecord parse(String line) {
        try {
            // Split by comma and trim every element
            String[] t = Arrays.stream(line.split(","))
                    .map(String::trim)
                    .toArray(String[]::new);

            if (t.length < 4) {
                throw new IllegalArgumentException("Incomplete CSV line");
            }

            return new EmployeeProjectRecord(
                    Long.parseLong(t[0]),
                    Long.parseLong(t[1]),
                    parser.parse(t[2]),
                    parser.parse(t[3])
            );
        } catch (Exception e) {
            log.warn(Logs.CSV_PARSE_ERROR, line);
            throw new BusinessException(ErrorCodes.CSV_PARSE_ERROR, Logs.CSV_INVALID_LINE_ERROR + line, e);
        }
    }

}