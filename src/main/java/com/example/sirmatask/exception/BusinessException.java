package com.example.sirmatask.exception;

import com.example.sirmatask.enums.ErrorCodes;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ErrorCodes errorCode;

    public BusinessException(ErrorCodes errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCodes errorCode,
                             String message,
                             Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

}