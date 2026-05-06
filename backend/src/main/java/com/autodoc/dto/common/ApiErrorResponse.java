package com.autodoc.dto.common;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
    Instant timestamp,
    int status,
    String code,
    String message,
    String path,
    String traceId,
    List<String> details
) {
}
