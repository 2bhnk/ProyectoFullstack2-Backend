package cl.duoc.machan.dto;

/**
 * Respuesta de autenticación: token de acceso, refresh token y datos del usuario.
 * El refresh token solo sirve en POST /api/v1/auth/refresh y tiene mayor vigencia.
 */
public record AuthResponse(
        String token,
        String refreshToken,
        String tokenType,
        long expiresInMs,
        long refreshExpiresInMs,
        UsuarioResponse usuario) {

    public static AuthResponse bearer(String token, String refreshToken,
                                      long expiresInMs, long refreshExpiresInMs,
                                      UsuarioResponse usuario) {
        return new AuthResponse(token, refreshToken, "Bearer", expiresInMs, refreshExpiresInMs, usuario);
    }
}
