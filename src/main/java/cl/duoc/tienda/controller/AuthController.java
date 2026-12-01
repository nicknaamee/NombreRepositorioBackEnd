package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.AuthResponseDTO;
import cl.duoc.tienda.dto.LoginRequestDTO;
import cl.duoc.tienda.dto.RegisterRequestDTO;
import cl.duoc.tienda.dto.UsuarioResponseDTO;
import cl.duoc.tienda.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST v1 para autenticacion y registro de usuarios (/api/v1/auth).
 * Expone /registro (usado por el frontend React) y /register (alias estandar en ingles).
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticacion v1", description = "Login, registro de clientes y consulta del perfil autenticado")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion", description = "Valida credenciales y devuelve token JWT + datos de usuario.")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping({"/registro", "/register"})
    @Operation(summary = "Registrar nuevo cliente", description = "Crea una cuenta con rol CLIENTE y retorna token JWT + usuario.")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody RegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    public record SolicitudRenovacion(String tokenRenovacion) {}

    @PostMapping("/renovar")
    @Operation(summary = "Renovar la sesion con un token de renovacion de un solo uso")
    public ResponseEntity<AuthResponseDTO> renovar(@RequestBody SolicitudRenovacion request) {
        return ResponseEntity.ok(authService.renovar(request.tokenRenovacion()));
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil actual", description = "Retorna los datos del usuario identificado por el token JWT.")
    public ResponseEntity<UsuarioResponseDTO> me(Authentication authentication) {
        return ResponseEntity.ok(authService.obtenerPerfilActual(authentication.getName()));
    }
}
