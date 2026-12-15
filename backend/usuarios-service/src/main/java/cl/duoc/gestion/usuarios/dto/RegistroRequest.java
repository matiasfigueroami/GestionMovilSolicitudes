package cl.duoc.gestion.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para que una persona cree su propia cuenta. Siempre se crea con perfil CLIENTE. */
public record RegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String password,

        @Size(max = 120, message = "La empresa admite hasta 120 caracteres")
        String empresa
) {
}
