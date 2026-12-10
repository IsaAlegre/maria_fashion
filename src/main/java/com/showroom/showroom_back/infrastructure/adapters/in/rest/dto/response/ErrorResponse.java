package com.showroom.showroom_back.infrastructure.adapters.in.rest.dto.response;


public record ErrorResponse(
        String code,
        String message
) {
}