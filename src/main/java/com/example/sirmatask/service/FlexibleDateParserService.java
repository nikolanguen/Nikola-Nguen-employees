package com.example.sirmatask.service;

import com.example.sirmatask.constant.Logs;
import com.example.sirmatask.enums.ErrorCodes;
import com.example.sirmatask.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
public class FlexibleDateParserService implements DateParser {

    private static final List<DateTimeFormatter> FORMATTERS = List.of(
            DateTimeFormatter.ISO_LOCAL_DATE,           // yyyy-MM-dd
            DateTimeFormatter.ofPattern("yyyy/MM/dd"),  // yyyy/MM/dd
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),  // redundantly safe
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),  // European/Bulgarian standard
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),  // European standard
            DateTimeFormatter.ofPattern("MM/dd/yyyy")   // US standard (last, to avoid ambiguity)
    );

    @Override
    public LocalDate parse(String value) {
        if (value == null) {
            return LocalDate.now();
        }

        String cleaned = value.trim();

        if (cleaned.isEmpty() || cleaned.equalsIgnoreCase("NULL")) {
            return LocalDate.now();
        }

        for (var formatter : FORMATTERS) {
            try {
                return LocalDate.parse(cleaned, formatter);
            } catch (Exception ignored) {
                // Silently try next formatter
            }
        }

        log.warn(Logs.INVALID_DATE_FORMAT + cleaned);
        throw new BusinessException(
                ErrorCodes.INVALID_DATE_FORMAT,
                Logs.INVALID_DATE_FORMAT + cleaned
        );
    }
}