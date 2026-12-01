package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.MensajeRequestDTO;
import cl.duoc.tienda.dto.MensajeResponseDTO;
import cl.duoc.tienda.entity.MensajeContacto;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.MensajeContactoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para guardar mensajes enviados desde contacto.html
 * y listarlos/eliminarlos desde el panel administrativo.
 */
@Service
public class MensajeContactoService {

    private final MensajeContactoRepository mensajeRepository;

    public MensajeContactoService(MensajeContactoRepository mensajeRepository) {
        this.mensajeRepository = mensajeRepository;
    }

    public MensajeResponseDTO crear(MensajeRequestDTO request) {
        MensajeContacto mensaje = new MensajeContacto();
        mensaje.setFecha(LocalDateTime.now());
        mensaje.setNombre(request.getNombre().trim());
        mensaje.setEmail(request.getEmail().trim().toLowerCase());
        mensaje.setAsunto(request.getAsunto().trim());
        mensaje.setMensaje(request.getMensaje().trim());

        return MensajeResponseDTO.desdeEntidad(mensajeRepository.save(mensaje));
    }

    public List<MensajeResponseDTO> listarTodos() {
        return mensajeRepository.findAllByOrderByFechaDesc().stream()
                .map(MensajeResponseDTO::desdeEntidad)
                .toList();
    }

    public void eliminar(Long id) {
        MensajeContacto existente = mensajeRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Mensaje no encontrado con id: " + id));
        mensajeRepository.delete(existente);
    }
}
