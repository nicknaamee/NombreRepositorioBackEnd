package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.BoletaItemRequestDTO;
import cl.duoc.tienda.dto.BoletaRequestDTO;
import cl.duoc.tienda.dto.BoletaResponseDTO;
import cl.duoc.tienda.entity.*;
import cl.duoc.tienda.exception.NegocioException;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.BoletaRepository;
import cl.duoc.tienda.repository.ProductoRepository;
import cl.duoc.tienda.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio transaccional para la emision y consulta de Boletas y sus DetalleBoleta.
 * Recalcula precios en el servidor y descuenta stock de forma atomica:
 * si una linea falla por falta de stock, @Transactional revierte toda la operacion.
 */
@Service
public class BoletaService {

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public BoletaService(
            BoletaRepository boletaRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository) {
        this.boletaRepository = boletaRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Genera una nueva boleta para el usuario autenticado (CLIENTE o ADMINISTRADOR).
     * El VENDEDOR tiene prohibido emitir compras (solo consulta productos y boletas).
     */
    @Transactional
    public BoletaResponseDTO crearBoleta(BoletaRequestDTO request, String emailUsuario) {
        Usuario comprador = buscarUsuarioPorEmail(emailUsuario);

        if (comprador.getRol() == Rol.VENDEDOR) {
            throw new AccessDeniedException("El vendedor solo consulta productos y boletas.");
        }

        Boleta boleta = new Boleta();
        boleta.setFecha(LocalDateTime.now());
        boleta.setUsuario(comprador);
        boleta.setPagoSimulado(!Boolean.FALSE.equals(request.getPagoSimulado()));

        BigDecimal totalCalculado = BigDecimal.ZERO;
        Set<Long> productosVistos = new HashSet<>();

        for (BoletaItemRequestDTO item : request.getLineas()) {
            Producto producto = resolverProducto(item);

            if (!productosVistos.add(producto.getId())) {
                throw new NegocioException("Producto repetido en el carrito: " + producto.getCodigo());
            }
            if (item.getCantidad() > producto.getStock()) {
                throw new NegocioException(
                        "Stock insuficiente para " + producto.getNombre() + " (disponible: " + producto.getStock() + ").",
                        HttpStatus.CONFLICT
                );
            }

            // Descuento de stock y calculo de subtotal con el precio oficial de la base de datos
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setCodigoProducto(producto.getCodigo());
            detalle.setNombreProducto(producto.getNombre());

            boleta.agregarDetalle(detalle);

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));
            totalCalculado = totalCalculado.add(subtotal);
        }

        boleta.setTotal(totalCalculado);
        Boleta guardada = boletaRepository.save(boleta);
        return BoletaResponseDTO.desdeEntidad(guardada);
    }

    public List<BoletaResponseDTO> listarTodas() {
        return boletaRepository.findAllByOrderByFechaDesc().stream()
                .map(BoletaResponseDTO::desdeEntidad)
                .toList();
    }

    public List<BoletaResponseDTO> listarMisBoletas(String emailUsuario) {
        Usuario usuario = buscarUsuarioPorEmail(emailUsuario);
        return boletaRepository.findByUsuarioIdOrderByFechaDesc(usuario.getId()).stream()
                .map(BoletaResponseDTO::desdeEntidad)
                .toList();
    }

    /**
     * Obtiene el detalle de una boleta.
     * Si el solicitante es CLIENTE, valida que la boleta le pertenezca.
     */
    public BoletaResponseDTO obtenerPorId(Long id, String emailUsuario) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada con id: " + id));

        Usuario actual = buscarUsuarioPorEmail(emailUsuario);
        if (actual.getRol() == Rol.CLIENTE && !boleta.getUsuario().getId().equals(actual.getId())) {
            throw new AccessDeniedException("No tienes permiso para ver boletas de otro usuario.");
        }

        return BoletaResponseDTO.desdeEntidad(boleta);
    }

    public void eliminar(Long id) {
        Boleta boleta = boletaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Boleta no encontrada con id: " + id));
        boletaRepository.delete(boleta);
    }

    private Usuario buscarUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado."));
    }

    private Producto resolverProducto(BoletaItemRequestDTO item) {
        if (item.getProductoId() != null) {
            return productoRepository.findParaCompraById(item.getProductoId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con id: " + item.getProductoId()));
        }
        if (item.getCodigo() != null && !item.getCodigo().isBlank()) {
            return productoRepository.findParaCompraByCodigoIgnoreCase(item.getCodigo().trim())
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado con codigo: " + item.getCodigo()));
        }
        throw new NegocioException("Cada linea debe incluir productoId o codigo.");
    }
}
