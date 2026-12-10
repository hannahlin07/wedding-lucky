
package com.wedding.lucky.exception;

/**
 * 找不到指定資源
 */
public class ResourceNotFoundException
        extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
