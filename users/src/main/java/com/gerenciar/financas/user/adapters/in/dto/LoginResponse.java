package com.gerenciar.financas.user.adapters.in.dto;

import java.util.UUID;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID id,
        String name,
        String email
) {
}
