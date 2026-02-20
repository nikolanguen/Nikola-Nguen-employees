package com.example.sirmatask.service;

import com.example.sirmatask.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FlexibleDateParserServiceTest {

    private FlexibleDateParserService parser;

    @BeforeEach
    void setUp() {
        parser = new FlexibleDateParserService();
    }

    @Test
    void parse_ShouldReturnNow_WhenValueIsNull() {
        LocalDate result = parser.parse(null);
        assertEquals(LocalDate.now(), result, "Null should be interpreted as today");
    }

    @ParameterizedTest
    @ValueSource(strings = {"NULL", "null", "  ", ""})
    void parse_ShouldReturnNow_WhenValueIsEquivalentToNull(String input) {
        LocalDate result = parser.parse(input);
        assertEquals(LocalDate.now(), result, "Empty or NULL strings should return today");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "2023-12-31",    // ISO_LOCAL_DATE
            "2023/12/31",    // yyyy/MM/dd
            "31-12-2023",    // dd-MM-yyyy
            "12/31/2023",    // MM/dd/yyyy
            "31/12/2023"     // dd/MM/yyyy
    })
    void parse_ShouldSupportMultipleFormats(String input) {
        LocalDate result = parser.parse(input);
        assertEquals(LocalDate.of(2023, 12, 31), result);
    }

    @Test
    void parse_ShouldHandleHiddenSpaces() {
        LocalDate result = parser.parse("  2023-01-01  ");
        assertEquals(LocalDate.of(2023, 1, 1), result);
    }

    @Test
    void parse_ShouldThrowException_WhenFormatIsUnsupported() {
        assertThrows(BusinessException.class, () -> parser.parse("31.12.2023"),
                "Should throw exception for unsupported dot-separated format");
    }
}