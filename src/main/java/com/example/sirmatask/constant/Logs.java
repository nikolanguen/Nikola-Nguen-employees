package com.example.sirmatask.constant;

public final class Logs {

    private Logs() {
    }

    public static final String CACHE_HIT =
            "Cache hit for csv file with hash: {}";

    public static final String CSV_STREAM_START =
            "Starting CSV streaming for file: {}";

    public static final String CSV_READ_ERROR =
            "Failed to read CSV file";

    public static final String CSV_PARSE_ERROR =
            "Invalid CSV line: {}";

    public static final String CSV_INVALID_LINE_ERROR =
            "Invalid CSV line ";

    public static final String INVALID_DATE_FORMAT =
            "Unsupported date format: ";

    public static final String FILE_PROCESSING_ERROR =
            "Failed to analyze file";

    public static final String NO_OVERLAP =
            "No overlapping employees found.";

    public static final String UNEXPECTED_ERROR =
            "Unexpected error: {}";

    public static final String PROCESSING_EXCEPTION =
            "Processing exception occurred: {}";

    public static final String RESOURCE_NOT_FOUND_LOG =
            "Resource not found: {}";

    public static final String RESOURCE_NOT_FOUND_ERROR =
            "RESOURCE_NOT_FOUND";

    public static final String RESOURCE_NOT_FOUND_MSG =
            "The requested resource was not found: ";

}