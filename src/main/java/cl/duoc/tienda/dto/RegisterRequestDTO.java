package cl.duoc.tienda.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.AssertTrue;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.List;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para el registro publico de nuevos clientes en POST /v1/auth/register.
 * El rol no se recibe desde el cliente porque el registro publico siempre crea CLIENTE.
 */
public class RegisterRequestDTO {

    private static final Map<String, List<String>> REGIONES = cargarRegiones();
    private static final String NOMBRE = "\\p{L}[\\p{L}\\p{M}]*(?:[ ’'-][\\p{L}\\p{M}]+)*";

    private static Map<String, List<String>> cargarRegiones() {
        try (var archivo = RegisterRequestDTO.class.getResourceAsStream("/regiones.json")) {
            return new ObjectMapper().readValue(archivo, new TypeReference<Map<String, List<String>>>() {});
        } catch (java.io.IOException ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    @JsonIgnore
    @AssertTrue(message = "La comuna debe pertenecer a la region seleccionada.")
    public boolean isUbicacionValida() {
        return region != null && comuna != null && REGIONES.getOrDefault(region, List.of()).contains(comuna);
    }

    @JsonIgnore
    @AssertTrue(message = "Fecha invalida o futura.")
    public boolean isFechaValida() {
        if (fecha == null || fecha.isBlank()) return true;
        try {
            return !LocalDate.parse(fecha).isAfter(LocalDate.now());
        } catch (DateTimeParseException ex) {
            return false;
        }
    }

    @JsonIgnore
    @AssertTrue(message = "RUN invalido.")
    public boolean isRunValido() {
        if (run == null || !run.matches("[1-9][0-9]{5,7}[0-9Kk]")) return false;
        int suma = 0;
        int peso = 2;
        for (int i = run.length() - 2; i >= 0; i--) {
            suma += (run.charAt(i) - '0') * peso;
            peso = peso == 7 ? 2 : peso + 1;
        }
        char esperado = "0123456789K".charAt((11 - suma % 11) % 11);
        return esperado == Character.toUpperCase(run.charAt(run.length() - 1));
    }

    @Pattern(regexp = NOMBRE, message = "Nombre invalido.")
    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres.")
    private String nombre;

    @NotBlank
    @Pattern(regexp = NOMBRE, message = "Apellidos invalidos.")
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres.")
    private String apellidos = "";

    @Size(max = 12, message = "El RUN no puede superar los 12 caracteres.")
    private String run;

    @NotBlank(message = "El correo es obligatorio.")
    @Pattern(regexp = "(?i)[a-z0-9_%+-]+(?:\\.[a-z0-9_%+-]+)*@(?:duoc\\.cl|profesor\\.duoc\\.cl|gmail\\.com)", message = "Dominio de correo no permitido.")
    @Email(message = "Ingresa un correo electronico valido.")
    @Size(max = 100, message = "El correo no puede superar los 100 caracteres.")
    private String email;

    @NotBlank(message = "La contrasena es obligatoria.")
    @Size(min = 4, max = 10, message = "La contrasena debe tener entre 4 y 10 caracteres.")
    @JsonAlias("clave")
    private String password;

    private String fecha = "";
    private String region = "";
    private String comuna = "";

    @NotBlank
    @Size(max = 300, message = "La direccion no puede superar los 300 caracteres.")
    private String direccion = "";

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
}
