package cl.duoc.tienda.dto;

import cl.duoc.tienda.entity.Rol;
import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO utilizado por el administrador para crear o editar usuarios en /v1/usuarios.
 * En edicion, la contrasena puede enviarse vacia para mantener la actual.
 */
public class UsuarioRequestDTO {

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
    private String nombre;

    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
    private String apellidos = "";

    @Size(max = 12, message = "El RUN no puede superar los 12 caracteres.")
    private String run;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "Ingresa un correo electronico valido.")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
    private String email;

    @JsonAlias("clave")
    @Size(max = 60, message = "La contrasena no puede superar los 60 caracteres.")
    private String password;

    private String fecha = "";
    private String region = "";
    private String comuna = "";

    @Size(max = 300, message = "La direccion no puede superar los 300 caracteres.")
    private String direccion = "";

    @NotNull(message = "El rol es obligatorio.")
    private Rol rol;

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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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
