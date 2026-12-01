package cl.duoc.tienda.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO para el endpoint POST /v1/auth/login.
 * Acepta tanto "password" como "clave" (usado por el frontend) gracias a @JsonAlias.
 */
public class LoginRequestDTO {

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El formato del correo no es valido.")
    private String email;

    @NotBlank(message = "La contrasena es obligatoria.")
    @JsonAlias("clave")
    private String password;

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
}
