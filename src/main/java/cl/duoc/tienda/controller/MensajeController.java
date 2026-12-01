package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.MensajeRequestDTO;
import cl.duoc.tienda.dto.MensajeResponseDTO;
import cl.duoc.tienda.service.MensajeContactoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST v1 para los mensajes de contacto (/api/v1/mensajes).
 * POST es publico (FormularioContacto.jsx) y GET/DELETE son exclusivos de ADMINISTRADOR.
 */
@RestController
@RequestMapping("/api/v1/mensajes")
@Tag(name = "Mensajes v1", description = "Buzon de mensajes de contacto")
public class MensajeController {

    private final MensajeContactoService mensajeService;

    public MensajeController(MensajeContactoService mensajeService) {
        this.mensajeService = mensajeService;
    }

    @PostMapping
    @Operation(summary = "Enviar mensaje de contacto (Publico)")
    public ResponseEntity<MensajeResponseDTO> crear(@Valid @RequestBody MensajeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mensajeService.crear(request));
    }

    @GetMapping
    @Operation(summary = "Listar mensajes recibidos (Solo ADMINISTRADOR)")
    public ResponseEntity<List<MensajeResponseDTO>> listar() {
        return ResponseEntity.ok(mensajeService.listarTodos());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mensaje (Solo ADMINISTRADOR)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mensajeService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
