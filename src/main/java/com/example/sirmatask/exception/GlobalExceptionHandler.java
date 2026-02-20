package com.example.sirmatask.exception;


import com.example.sirmatask.data.response.ApiErrorResponse;
import com.example.sirmatask.enums.ErrorCodes;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;

import static com.example.sirmatask.constant.Logs.PROCESSING_EXCEPTION;
import static com.example.sirmatask.constant.Logs.RESOURCE_NOT_FOUND_ERROR;
import static com.example.sirmatask.constant.Logs.RESOURCE_NOT_FOUND_LOG;
import static com.example.sirmatask.constant.Logs.RESOURCE_NOT_FOUND_MSG;
import static com.example.sirmatask.constant.Logs.UNEXPECTED_ERROR;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(BusinessException ex) {
        HttpStatus status = mapStatus(ex.getErrorCode());

        log.error(PROCESSING_EXCEPTION, ex.getMessage(), ex);

        ApiErrorResponse response = new ApiErrorResponse(
                ex.getErrorCode().name(),
                ex.getMessage(),
                status.value(),
                Instant.now()
        );

        return new ResponseEntity<>(response, status);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            NoResourceFoundException ex) {

        log.warn(RESOURCE_NOT_FOUND_LOG, ex.getResourcePath());

        ApiErrorResponse response = new ApiErrorResponse(
                RESOURCE_NOT_FOUND_ERROR,
                RESOURCE_NOT_FOUND_MSG + ex.getResourcePath(),
                HttpStatus.NOT_FOUND.value(),
                Instant.now()
        );

        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception ex) {

        log.error(UNEXPECTED_ERROR, ex.getMessage());

        ApiErrorResponse response = new ApiErrorResponse(
                ErrorCodes.FILE_PROCESSING_ERROR.name(),
                ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                Instant.now()
        );

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private HttpStatus mapStatus(ErrorCodes code) {
        return switch (code) {
            case CSV_READ_ERROR,
                 CSV_PARSE_ERROR,
                 INVALID_DATE_FORMAT -> HttpStatus.BAD_REQUEST;

            case NO_OVERLAP_FOUND -> HttpStatus.NOT_FOUND;

            case FILE_PROCESSING_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

}