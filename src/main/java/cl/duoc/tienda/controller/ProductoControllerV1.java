package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.ProductoRequestDTO;
import cl.duoc.tienda.dto.ProductoResponseDTO;
import cl.duoc.tienda.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST v1 para el catalogo y CRUD completo de productos (/api/v1/productos).
 * Acepta tanto ID numerico como codigo de producto (ej: FOC01) en GET, PUT y DELETE
 * para coincidir con las rutas enviadas por api.js del frontend.
 */
@RestController
@RequestMapping("/api/v1/productos")
@Tag(name = "Productos v1", description = "CRUD basico y consulta de catalogo compatible con el frontend")
public class ProductoControllerV1 {

    private final ProductoService productoService;

    public ProductoControllerV1(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos (v1)")
    public ResponseEntity<List<ProductoResponseDTO>> listar() {
        return ResponseEntity.ok(productoService.listarV1());
    }

    @GetMapping("/{idOCodigo}")
    @Operation(summary = "Obtener producto por ID o codigo (v1)")
    public ResponseEntity<ProductoResponseDTO> obtener(@PathVariable String idOCodigo) {
        return ResponseEntity.ok(productoService.obtenerPorIdOCodigoV1(idOCodigo));
    }

    @GetMapping("/codigo/{codigo}")
    @Operation(summary = "Obtener producto por codigo exacto (v1)")
    public ResponseEntity<ProductoResponseDTO> obtenerPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(productoService.obtenerPorCodigoV1(codigo));
    }

    @PostMapping
    @Operation(summary = "Crear producto (Solo ADMINISTRADOR)")
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{idOCodigo}")
    @Operation(summary = "Actualizar producto por ID o codigo (Solo ADMINISTRADOR)")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable String idOCodigo,
            @Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.ok(productoService.actualizar(idOCodigo, request));
    }

    @DeleteMapping("/{idOCodigo}")
    @Operation(summary = "Eliminar producto por ID o codigo (Solo ADMINISTRADOR)")
    public ResponseEntity<Void> eliminar(@PathVariable String idOCodigo) {
        productoService.eliminar(idOCodigo);
        return ResponseEntity.noContent().build();
    }
}
