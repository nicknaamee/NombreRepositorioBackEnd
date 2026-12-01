package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Rol;
import cl.duoc.tienda.entity.Usuario;

/**
 * DTO de salida para exponer datos de Usuario sin incluir nunca el hash de la contrasena.
 * Sus nombres de atributos coinciden con los que renderiza Administracion.jsx y Cuenta.jsx.
 */
public class UsuarioResponseDTO {

    private Long id;
    private String nombre;
    private String apellidos;
    private String run;
    private String email;
    private String fecha;
    private String region;
    private String comuna;
    private String direccion;
    private Rol rol;

    public static UsuarioResponseDTO desdeEntidad(Usuario u) {
        UsuarioResponseDTO dto = new UsuarioResponseDTO();
        dto.id = u.getId();
        dto.nombre = u.getNombre();
        dto.apellidos = u.getApellidos();
        dto.run = u.getRun();
        dto.email = u.getEmail();
        dto.fecha = u.getFecha();
        dto.region = u.getRegion();
        dto.comuna = u.getComuna();
        dto.direccion = u.getDireccion();
        dto.rol = u.getRol();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getRun() {
        return run;
    }

    public void setRun(String run) {
        this.run = run;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getComuna() {
        return comuna;
    }

    public void setComuna(String comuna) {
        this.comuna = comuna;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
