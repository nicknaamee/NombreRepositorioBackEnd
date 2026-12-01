package cl.duoc.tienda.service;

import cl.duoc.tienda.dto.UsuarioRequestDTO;
import cl.duoc.tienda.dto.UsuarioResponseDTO;
import cl.duoc.tienda.entity.Rol;
import cl.duoc.tienda.entity.Usuario;
import cl.duoc.tienda.exception.NegocioException;
import cl.duoc.tienda.exception.RecursoNoEncontradoException;
import cl.duoc.tienda.repository.BoletaRepository;
import cl.duoc.tienda.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio CRUD para la gestion administrativa de usuarios (/v1/usuarios).
 * Protege la integridad de correos, RUN, cifrado BCrypt y evita que un administrador
 * se auto-elimine o se quite su propio rol.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BoletaRepository boletaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            BoletaRepository boletaRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.boletaRepository = boletaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResponseDTO::desdeEntidad)
                .toList();
    }

    public UsuarioResponseDTO obtenerPorId(Long id) {
        return UsuarioResponseDTO.desdeEntidad(buscarEntidad(id));
    }

    public UsuarioResponseDTO crear(UsuarioRequestDTO request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new NegocioException("La contrasena es obligatoria al crear un usuario.");
        }

        String email = request.getEmail().trim().toLowerCase();
        String run = normalizarRun(request.getRun());
        validarUnicidad(email, run, null);

        Usuario usuario = new Usuario();
        aplicarDatos(usuario, request, email, run);
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));

        return UsuarioResponseDTO.desdeEntidad(usuarioRepository.save(usuario));
    }

    public UsuarioResponseDTO actualizar(Long id, UsuarioRequestDTO request, String emailAdminActual) {
        Usuario existente = buscarEntidad(id);
        String email = request.getEmail().trim().toLowerCase();
        String run = normalizarRun(request.getRun());

        validarUnicidad(email, run, id);

        // Regla de seguridad: el administrador en sesion no puede degradar su propio rol
        if (existente.getEmail().equalsIgnoreCase(emailAdminActual) && request.getRol() != Rol.ADMINISTRADOR) {
            throw new NegocioException("No puedes quitar el rol de Administrador a tu propia cuenta.");
        }

        aplicarDatos(existente, request, email, run);

        // En edicion, si la contrasena viene vacia se conserva el hash BCrypt anterior
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existente.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return UsuarioResponseDTO.desdeEntidad(usuarioRepository.save(existente));
    }

    public void eliminar(Long id, String emailAdminActual) {
        Usuario usuario = buscarEntidad(id);

        if (usuario.getEmail().equalsIgnoreCase(emailAdminActual)) {
            throw new NegocioException("No puedes eliminar tu propia cuenta en sesion.");
        }
        if (!boletaRepository.findByUsuarioIdOrderByFechaDesc(id).isEmpty()) {
            throw new NegocioException(
                    "No se puede eliminar el usuario porque tiene boletas registradas.",
                    HttpStatus.CONFLICT
            );
        }

        usuarioRepository.delete(usuario);
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con id: " + id));
    }

    private void validarUnicidad(String email, String run, Long idActual) {
        usuarioRepository.findByEmailIgnoreCase(email).ifPresent(u -> {
            if (!u.getId().equals(idActual)) {
                throw new NegocioException("Ya existe una cuenta con ese correo.", HttpStatus.CONFLICT);
            }
        });
        if (run != null) {
            usuarioRepository.findAll().stream()
                    .filter(u -> run.equalsIgnoreCase(u.getRun()) && !u.getId().equals(idActual))
                    .findFirst()
                    .ifPresent(u -> {
                        throw new NegocioException("Ya existe una cuenta con ese RUN.", HttpStatus.CONFLICT);
                    });
        }
    }

    private void aplicarDatos(Usuario u, UsuarioRequestDTO r, String email, String run) {
        u.setNombre(r.getNombre().trim());
        u.setApellidos(r.getApellidos() == null ? "" : r.getApellidos().trim());
        u.setRun(run);
        u.setEmail(email);
        u.setFecha(r.getFecha() == null ? "" : r.getFecha().trim());
        u.setRegion(r.getRegion() == null ? "" : r.getRegion().trim());
        u.setComuna(r.getComuna() == null ? "" : r.getComuna().trim());
        u.setDireccion(r.getDireccion() == null ? "" : r.getDireccion().trim());
        u.setRol(r.getRol());
    }

    private String normalizarRun(String run) {
        return (run == null || run.isBlank()) ? null : run.trim().toUpperCase();
    }
}
