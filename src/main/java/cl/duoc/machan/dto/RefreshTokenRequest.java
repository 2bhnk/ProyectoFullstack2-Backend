package cl.duoc.machan.dto;

import jakarta.validation.constraints.NotBlank;

/** Solicitud de renovación de sesión: el refresh token emitido en el login. */
public record RefreshTokenRequest(
        @NotBlank(message = "El refresh token es obligatorio") String refreshToken) {
}
