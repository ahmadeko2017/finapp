package com.example.finapp.domain.dto.auth;

public record MfaSetupResponse(String secret, String otpauthUri) {}
