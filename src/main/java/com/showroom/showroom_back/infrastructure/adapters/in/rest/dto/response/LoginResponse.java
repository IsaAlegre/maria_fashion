package com.showroom.showroom_back.infrastructure.adapters.in.rest.dto.response;

/**
 * El token ya no viaja en el body: va en la cookie HttpOnly.
 * Solo se informa el tiempo de vida para que el frontend sepa cuándo vence la sesión.
 */
public record LoginResponse(long expiresIn) {
}