
package com.wedding.lucky.exception;

import java.time.Instant;
import java.util.Map;

/**
 * API 共用錯誤回傳格式
 */
public record ApiError(

        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        Map<String, String> fieldErrors

) {
}
