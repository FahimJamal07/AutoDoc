package com.autodoc.dto.user;

import com.autodoc.entity.enums.UserRole;

public record UserResponse(
    Long id,
    String email,
    String displayName,
    UserRole role
) {
}
