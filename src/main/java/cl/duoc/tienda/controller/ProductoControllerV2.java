package cl.duoc.tienda.controller;

import cl.duoc.tienda.dto.ProductoRequestDTO;
import cl.duoc.tienda.dto.ProductoResponseDTO;
import cl.duoc.tienda.dto.ProductoV2ResponseDTO;
import cl.duoc.tienda.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST v2 para productos (/api/v2/productos).
 * Evolucion de la API v1: incorpora filtros por query params,
 * indicadores calculados (disponible, stockCritico), detalle de categoria
 * y endpoint /stock-critico para gestion interna.
 */
@RestController
@RequestMapping("/api/v2/productos")
@Tag(name = "Productos v2", description = "Version mejorada con filtros, stock critico y detalle de categoria")
public class ProductoControllerV2 {

    private final ProductoService productoService;

    public ProductoControllerV2(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    @Operation(summary = "Listar productos con filtros opcionales (v2)")
    public ResponseEntity<List<ProductoV2ResponseDTO>> listar(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) Boolean soloDisponibles,
            @RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(productoService.listarV2(categoria, soloDisponibles, buscar));
    }

    @GetMapping("/{idOCodigo}")
    @Operation(summary = "Obtener producto enriquecido por ID o codigo (v2)")
    public ResponseEntity<ProductoV2ResponseDTO> obtener(@PathVariable String idOCodigo) {
        return ResponseEntity.ok(productoService.obtenerPorIdOCodigoV2(idOCodigo));
    }

    @GetMapping("/stock-critico")
    @Operation(summary = "Listar productos con stock critico (ADMINISTRADOR o VENDEDOR)")
    public ResponseEntity<List<ProductoV2ResponseDTO>> listarStockCritico() {
        return ResponseEntity.ok(productoService.listarStockCriticoV2());
    }

    @PostMapping
    @Operation(summary = "Crear producto (v2 - Solo ADMINISTRADOR)")
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request));
    }

    @PutMapping("/{idOCodigo}")
    @Operation(summary = "Actualizar producto (v2 - Solo ADMINISTRADOR)")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable String idOCodigo,
            @Valid @RequestBody ProductoRequestDTO request) {
        return ResponseEntity.ok(productoService.actualizar(idOCodigo, request));
    }

    @DeleteMapping("/{idOCodigo}")
    @Operation(summary = "Eliminar producto (v2 - Solo ADMINISTRADOR)")
    public ResponseEntity<Void> eliminar(@PathVariable String idOCodigo) {
        productoService.eliminar(idOCodigo);
        return ResponseEntity.noContent().build();
    }
}
