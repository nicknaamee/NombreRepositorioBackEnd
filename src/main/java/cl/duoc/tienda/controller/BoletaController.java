package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.BoletaRequestDTO;
import cl.duoc.tienda.dto.BoletaResponseDTO;
import cl.duoc.tienda.service.BoletaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST v1 para ordenes / boletas de compra.
 * Atiende tanto /api/v1/ordenes (usado por el frontend) como /api/v1/boletas (pauta).
 */
@RestController
@RequestMapping({"/api/v1/boletas", "/api/v1/ordenes"})
@Tag(name = "Boletas y Ordenes v1", description = "Creacion de compras y consulta de boletas/ordenes segun rol")
public class BoletaController {

    private final BoletaService boletaService;

    public BoletaController(BoletaService boletaService) {
        this.boletaService = boletaService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las boletas/ordenes (ADMINISTRADOR o VENDEDOR)")
    public ResponseEntity<List<BoletaResponseDTO>> listarTodas() {
        return ResponseEntity.ok(boletaService.listarTodas());
    }

    @GetMapping({"/mis-boletas", "/mis-ordenes"})
    @Operation(summary = "Listar boletas/ordenes del usuario autenticado")
    public ResponseEntity<List<BoletaResponseDTO>> listarMisBoletas(Authentication authentication) {
        return ResponseEntity.ok(boletaService.listarMisBoletas(authentication.getName()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener detalle de una boleta/orden por ID")
    public ResponseEntity<BoletaResponseDTO> obtenerPorId(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(boletaService.obtenerPorId(id, authentication.getName()));
    }

    @PostMapping
    @Operation(summary = "Crear nueva boleta/orden de compra (CLIENTE o ADMINISTRADOR)")
    public ResponseEntity<BoletaResponseDTO> crear(
            @Valid @RequestBody BoletaRequestDTO request,
            Authentication authentication) {
        BoletaResponseDTO creada = boletaService.crearBoleta(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar boleta/orden (Solo ADMINISTRADOR)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        boletaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
