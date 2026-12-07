package cl.duoc.machan.service;

import cl.duoc.machan.dto.AuthResponse;
import cl.duoc.machan.dto.LoginRequest;
import cl.duoc.machan.dto.RegistroRequest;
import cl.duoc.machan.dto.UsuarioResponse;
import cl.duoc.machan.exception.ApiException;
import cl.duoc.machan.model.Rol;
import cl.duoc.machan.model.Usuario;
import cl.duoc.machan.repository.UsuarioRepository;
import cl.duoc.machan.security.JwtService;
import cl.duoc.machan.util.RunValidator;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Autenticación: registro, login, emisión y renovación de tokens JWT. */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /** Registra un nuevo cliente (rol siempre CLIENTE por seguridad). */
    @Transactional
    public AuthResponse registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        String run = RunValidator.normalizar(request.run());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflicto("Este correo ya se encuentra registrado.");
        }
        if (!RunValidator.esValido(run)) {
            throw ApiException.badRequest("El RUN ingresado no es válido.");
        }
        if (usuarioRepository.existsByRunIgnoreCase(run)) {
            throw ApiException.conflicto("Este RUN ya se encuentra registrado.");
        }

        Usuario usuario = new Usuario(
                request.nombre().trim(),
                request.apellidos().trim(),
                run,
                email,
                passwordEncoder.encode(request.password()),
                request.direccion().trim(),
                Rol.CLIENTE);
        usuarioRepository.save(usuario);

        return emitirSesion(usuario);
    }

    /** Valida credenciales contra la BD y emite access + refresh token. */
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));

        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.badRequest("Correo o contraseña incorrectos."));

        return emitirSesion(usuario);
    }

    /** Emite un access token y un refresh token con los datos del usuario. */
    public AuthResponse emitirSesion(Usuario usuario) {
        String token = jwtService.generarToken(usuario);
        String refreshToken = jwtService.generarTokenRenovacion(usuario);
        return AuthResponse.bearer(
                token,
                refreshToken,
                jwtService.getExpirationMs(),
                jwtService.getRefreshExpirationMs(),
                toResponse(usuario));
    }

    /**
     * Renueva la sesión con un refresh token.
     * Rota el refresh token: el anterior deja de ser necesario y se entrega uno nuevo.
     */
    public AuthResponse refrescar(String refreshToken) {
        if (!jwtService.esTokenDeRenovacion(refreshToken)) {
            throw ApiException.noAutorizado("El refresh token es inválido o expiró. Inicia sesión nuevamente.");
        }
        String email = jwtService.extraerEmail(refreshToken);
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.noAutorizado("El usuario de la sesión ya no existe."));
        return emitirSesion(usuario);
    }

    public UsuarioResponse toResponse(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getRun(),
                usuario.getEmail(),
                usuario.getDireccion(),
                usuario.getRol());
    }
}
