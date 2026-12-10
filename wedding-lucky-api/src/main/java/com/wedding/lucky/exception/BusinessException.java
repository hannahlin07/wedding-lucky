
package com.wedding.lucky.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 業務邏輯例外
 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public BusinessException(
            HttpStatus status,
            String code,
            String message
    ) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
