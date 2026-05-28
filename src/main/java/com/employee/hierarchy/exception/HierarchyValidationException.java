package com.employee.hierarchy.exception;

public class HierarchyValidationException extends RuntimeException {
    public HierarchyValidationException(String message) {
        super(message);
    }

    public HierarchyValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
