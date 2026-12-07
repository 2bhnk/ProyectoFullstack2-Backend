package cl.duoc.machan.security;

import cl.duoc.machan.model.Rol;
import cl.duoc.machan.model.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Servicio de creación, validación y renovación de tokens JWT.
 *
 * El token se firma con HMAC-SHA256 y contiene:
 *  - sub: correo del usuario
 *  - nombre, rol e id: datos para el frontend
 *  - tipo: "access" o "refresh" (evita usar un token por el otro)
 *  - iat / exp: emisión y vencimiento
 *
 * El refresh token no sirve para llamar endpoints protegidos: solo se acepta
 * en POST /api/v1/auth/refresh. Así, si un access token se filtra, su vida es corta.
 */
@Service
public class JwtService {

    public static final String TIPO_ACCESO = "access";
    public static final String TIPO_RENOVACION = "refresh";

    private final SecretKey key;
    private final long expirationMs;
    private final long refreshExpirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs,
            @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    /** Genera un token de acceso (1 hora por defecto). */
    public String generarToken(Usuario usuario) {
        return construir(usuario, expirationMs, TIPO_ACCESO);
    }

    /** Genera un token de renovación (24 horas por defecto). */
    public String generarTokenRenovacion(Usuario usuario) {
        return construir(usuario, refreshExpirationMs, TIPO_RENOVACION);
    }

    private String construir(Usuario usuario, long ttlMs, String tipo) {
        Date ahora = new Date();
        return Jwts.builder()
                .id(UUID.randomUUID().toString())
                .subject(usuario.getEmail())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .claim("id", usuario.getId())
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + ttlMs))
                .signWith(key)
                .compact();
    }

    /** Extrae el correo (subject) de un token. Lanza excepción si es inválido o expiró. */
    public String extraerEmail(String token) {
        return parsear(token).getSubject();
    }

    /** Extrae el rol del token. */
    public Rol extraerRol(String token) {
        return Rol.valueOf(parsear(token).get("rol", String.class));
    }

    /** Extrae el tipo de token ("access" o "refresh"). */
    public String extraerTipo(String token) {
        return parsear(token).get("tipo", String.class);
    }

    /** Indica si el token es un access token válido (firma, expiración y tipo). */
    public boolean esTokenDeAcceso(String token) {
        return esValido(token) && TIPO_ACCESO.equals(extraerTipo(token));
    }

    /** Indica si el token es un refresh token válido (firma, expiración y tipo). */
    public boolean esTokenDeRenovacion(String token) {
        return esValido(token) && TIPO_RENOVACION.equals(extraerTipo(token));
    }

    /** Valida que el token sea auténtico y no haya expirado. */
    public boolean esValido(String token) {
        try {
            parsear(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims parsear(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Milisegundos restantes de vigencia del token (negativo si expiró). */
    public long milisegundosRestantes(String token) {
        Date exp = parsear(token).getExpiration();
        return exp.getTime() - System.currentTimeMillis();
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public long getRefreshExpirationMs() {
        return refreshExpirationMs;
    }
}
