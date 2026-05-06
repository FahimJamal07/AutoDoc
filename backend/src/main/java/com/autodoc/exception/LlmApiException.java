package com.autodoc.exception;

public class LlmApiException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    public LlmApiException(String message) {
        super(message);
    }
    
    public LlmApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
