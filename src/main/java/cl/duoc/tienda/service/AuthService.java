package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.AuthResponseDTO;
import cl.duoc.tienda.dto.LoginRequestDTO;
import cl.duoc.tienda.dto.RegisterRequestDTO;
import cl.duoc.tienda.dto.UsuarioResponseDTO;
import cl.duoc.tienda.entity.Rol;
import cl.duoc.tienda.entity.Usuario;
import cl.duoc.tienda.exception.NegocioException;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.UsuarioRepository;
import cl.duoc.tienda.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import cl.duoc.tienda.entity.RenovacionSesion;
import cl.duoc.tienda.repository.RenovacionSesionRepository;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

/**
 * Servicio de autenticacion y registro de usuarios.
 * - login: valida con Spring Security (BCrypt) y emite JWT.
 * - register/registro: crea siempre con rol CLIENTE (el frontend no puede
 * elegir el rol).
 * - obtenerPerfilActual: retorna los datos publicos del usuario identificado
 * por su JWT.
 *
 * La respuesta de login/registro incluye { "token": "...", "usuario": { ... } }
 * que es la estructura que espera api.js (pedirRest ->
 * sessionStorage.setItem(token) -> return data.usuario).
 */
@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private final RenovacionSesionRepository renovaciones;
    private final SecureRandom aleatorio = new SecureRandom();

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService, RenovacionSesionRepository renovaciones) {
        this.renovaciones = renovaciones;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Valida credenciales con Spring Security y retorna { token, usuario }.
     * El campo "clave" enviado por el frontend se mapea a "password" via @JsonAlias
     * en el DTO.
     */
    @Transactional
    public AuthResponseDTO login(LoginRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        return emitirSesion(usuario, Instant.now().plus(1, ChronoUnit.DAYS));
    }

    /**
     * Registra publicamente un nuevo cliente.
     * El rol siempre es CLIENTE; el frontend envia { email, clave, nombre, ... }.
     */
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase();
        String run = normalizarRun(request.getRun());

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new NegocioException("Ya existe una cuenta registrada con ese correo.", HttpStatus.CONFLICT);
        }
        if (run != null && usuarioRepository.existsByRunIgnoreCase(run)) {
            throw new NegocioException("Ya existe una cuenta registrada con ese RUN.", HttpStatus.CONFLICT);
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.getNombre().trim());
        nuevo.setApellidos(textoSeguro(request.getApellidos()));
        nuevo.setRun(run);
        nuevo.setEmail(email);
        nuevo.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevo.setFecha(textoSeguro(request.getFecha()));
        nuevo.setRegion(textoSeguro(request.getRegion()));
        nuevo.setComuna(textoSeguro(request.getComuna()));
        nuevo.setDireccion(textoSeguro(request.getDireccion()));
        nuevo.setRol(Rol.CLIENTE);

        Usuario guardado = usuarioRepository.save(nuevo);
        return emitirSesion(guardado, Instant.now().plus(1, ChronoUnit.DAYS));
    }

    /**
     * Retorna el perfil del usuario autenticado. Usado en GET /api/v1/auth/me.
     */
    public UsuarioResponseDTO obtenerPerfilActual(String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
        return UsuarioResponseDTO.desdeEntidad(usuario);
    }

    @Transactional
    public AuthResponseDTO renovar(String tokenRenovacion) {
        if (tokenRenovacion == null || !tokenRenovacion.matches("[A-Za-z0-9_-]{43}")) {
            throw renovacionInvalida();
        }
        String huella = huella(tokenRenovacion);
        RenovacionSesion anterior = renovaciones.findById(huella).orElseThrow(this::renovacionInvalida);
        if (!anterior.getVence().isAfter(Instant.now()) || renovaciones.consumir(huella) != 1) {
            throw renovacionInvalida();
        }
        Usuario usuario = usuarioRepository.findById(anterior.getUsuarioId()).orElseThrow(this::renovacionInvalida);
        return emitirSesion(usuario, anterior.getVence());
    }

    private NegocioException renovacionInvalida() {
        return new NegocioException("Renovacion de sesion invalida o vencida.", HttpStatus.UNAUTHORIZED);
    }

    private AuthResponseDTO emitirSesion(Usuario usuario, Instant vence) {
        byte[] bytes = new byte[32];
        aleatorio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        renovaciones.eliminarVencidas(Instant.now());
        renovaciones.save(new RenovacionSesion(huella(token), usuario.getId(), vence));
        AuthResponseDTO respuesta = AuthResponseDTO.crear(jwtService.generarToken(usuario), usuario);
        respuesta.setTokenRenovacion(token);
        return respuesta;
    }

    private String huella(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private String normalizarRun(String run) {
        return (run == null || run.isBlank()) ? null : run.trim().toUpperCase();
    }

    private String textoSeguro(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
