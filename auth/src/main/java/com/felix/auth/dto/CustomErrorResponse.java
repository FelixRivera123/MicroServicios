package com.felix.auth.dto;

public record CustomErrorResponse(
        int codigo,
        String mensaje
) { }
