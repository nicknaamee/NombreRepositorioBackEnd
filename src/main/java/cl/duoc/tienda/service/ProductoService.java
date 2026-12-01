package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.ProductoRequestDTO;
import cl.duoc.tienda.dto.ProductoResponseDTO;
import cl.duoc.tienda.dto.ProductoV2ResponseDTO;
import cl.duoc.tienda.entity.Categoria;
import cl.duoc.tienda.entity.DetalleBoleta;
import cl.duoc.tienda.entity.Producto;
import cl.duoc.tienda.exception.NegocioException;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.CategoriaRepository;
import cl.duoc.tienda.repository.DetalleBoletaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Servicio de negocio para la gestion de productos.
 * Soporta busqueda por id numerico o por codigo (ej: "FOC01"), ya que el frontend
 * utiliza el codigo en PUT/DELETE /api/v1/productos/{codigo}.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final DetalleBoletaRepository detalleBoletaRepository;

    public ProductoService(
            ProductoRepository productoRepository,
            CategoriaRepository categoriaRepository,
            DetalleBoletaRepository detalleBoletaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
        this.detalleBoletaRepository = detalleBoletaRepository;
    }

    // ==================== OPERACIONES V1 ====================

    public List<ProductoResponseDTO> listarV1() {
        return productoRepository.findAll().stream()
                .map(ProductoResponseDTO::desdeEntidad)
                .toList();
    }

    public ProductoResponseDTO obtenerPorIdOCodigoV1(String idOCodigo) {
        return ProductoResponseDTO.desdeEntidad(buscarPorIdOCodigo(idOCodigo));
    }

    public ProductoResponseDTO obtenerPorCodigoV1(String codigo) {
        Producto producto = productoRepository.findByCodigoIgnoreCase(codigo.trim())
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con codigo: " + codigo));
        return ProductoResponseDTO.desdeEntidad(producto);
    }

    // ==================== OPERACIONES V2 ====================

    public List<ProductoV2ResponseDTO> listarV2(String categoria, Boolean soloDisponibles, String buscar) {
        String filtroTexto = (buscar == null || buscar.isBlank()) ? null : buscar.trim().toLowerCase();

        return productoRepository.findAll().stream()
                .filter(p -> categoria == null || categoria.isBlank()
                        || (p.getCategoria() != null && p.getCategoria().getNombre().equalsIgnoreCase(categoria.trim())))
                .filter(p -> !Boolean.TRUE.equals(soloDisponibles) || (p.getStock() != null && p.getStock() > 0))
                .filter(p -> filtroTexto == null
                        || p.getNombre().toLowerCase().contains(filtroTexto)
                        || p.getCodigo().toLowerCase().contains(filtroTexto))
                .map(ProductoV2ResponseDTO::desdeEntidadV2)
                .toList();
    }

    public ProductoV2ResponseDTO obtenerPorIdOCodigoV2(String idOCodigo) {
        return ProductoV2ResponseDTO.desdeEntidadV2(buscarPorIdOCodigo(idOCodigo));
    }

    public List<ProductoV2ResponseDTO> listarStockCriticoV2() {
        return productoRepository.findByCriticoIsNotNull().stream()
                .filter(p -> p.getStock() <= p.getCritico())
                .map(ProductoV2ResponseDTO::desdeEntidadV2)
                .toList();
    }

    // ==================== ESCRITURA (ADMINISTRADOR) ====================

    public ProductoResponseDTO crear(ProductoRequestDTO request) {
        String codigo = generarCodigoSiVacio(request.getCodigo());
        if (productoRepository.existsByCodigoIgnoreCase(codigo)) {
            throw new NegocioException("Ya existe un producto con el codigo: " + codigo, HttpStatus.CONFLICT);
        }

        Producto producto = new Producto();
        producto.setCodigo(codigo);
        aplicarCampos(producto, request);

        return ProductoResponseDTO.desdeEntidad(productoRepository.save(producto));
    }

    public ProductoResponseDTO actualizar(String idOCodigo, ProductoRequestDTO request) {
        Producto existente = buscarPorIdOCodigo(idOCodigo);

        if (request.getCodigo() != null && !request.getCodigo().isBlank()) {
            String nuevoCodigo = request.getCodigo().trim().toUpperCase();
            productoRepository.findByCodigoIgnoreCase(nuevoCodigo).ifPresent(p -> {
                if (!p.getId().equals(existente.getId())) {
                    throw new NegocioException("Ya existe otro producto con el codigo: " + nuevoCodigo, HttpStatus.CONFLICT);
                }
            });
            existente.setCodigo(nuevoCodigo);
        }

        aplicarCampos(existente, request);
        return ProductoResponseDTO.desdeEntidad(productoRepository.save(existente));
    }

    /**
     * Elimina un producto del catalogo desvinculandolo de boletas historicas,
     * de modo que las ordenes ya emitidas conserven codigoProducto, nombreProducto y precioUnitario.
     */
    @Transactional
    public void eliminar(String idOCodigo) {
        Producto existente = buscarPorIdOCodigo(idOCodigo);
        List<DetalleBoleta> detallesAsociados = detalleBoletaRepository.findByProductoId(existente.getId());
        for (DetalleBoleta detalle : detallesAsociados) {
            detalle.setProducto(null);
        }
        detalleBoletaRepository.saveAll(detallesAsociados);
        productoRepository.delete(existente);
    }

    // ==================== METODOS AUXILIARES ====================

    private Producto buscarPorIdOCodigo(String idOCodigo) {
        String clave = idOCodigo == null ? "" : idOCodigo.trim();
        if (clave.matches("\\d+")) {
            Long id = Long.parseLong(clave);
            return productoRepository.findById(id)
                    .or(() -> productoRepository.findByCodigoIgnoreCase(clave))
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + idOCodigo));
        }
        return productoRepository.findByCodigoIgnoreCase(clave)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con codigo: " + idOCodigo));
    }

    private void aplicarCampos(Producto p, ProductoRequestDTO r) {
        p.setNombre(r.getNombre().trim());
        p.setDescripcion(r.getDescripcion() == null ? "" : r.getDescripcion().trim());
        p.setPrecio(r.getPrecio());
        p.setStock(r.getStock());
        p.setCritico(r.getCritico());
        p.setImagen(r.getImagen() == null ? "" : r.getImagen().trim());
        p.setCategoria(resolverCategoria(r));
    }

    private Categoria resolverCategoria(ProductoRequestDTO r) {
        if (r.getCategoriaId() != null) {
            return categoriaRepository.findById(r.getCategoriaId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada con id: " + r.getCategoriaId()));
        }
        if (r.getCategoria() != null && !r.getCategoria().isBlank()) {
            return categoriaRepository.findByNombreIgnoreCase(r.getCategoria().trim())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Categoria no encontrada: " + r.getCategoria()));
        }
        throw new NegocioException("Debes indicar categoriaId o el nombre de la categoria.");
    }

    private String generarCodigoSiVacio(String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            return codigo.trim().toUpperCase();
        }
        return "PRD-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
