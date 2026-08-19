package com.felix.commons.dto;

public record CustomErrorResponse(
        int codigo,
        String mensaje
) { }
