package cl.duoc.gestion.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cambios que una persona hace a su propio perfil. Siempre pide la contraseña actual.
 * Si passwordNueva viene vacía, la contraseña no cambia. No permite cambiar el perfil (rol).
 */
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre admite hasta 100 caracteres")
        String nombre,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String correo,

        @NotBlank(message = "Ingresa tu contraseña actual")
        String passwordActual,

        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String passwordNueva
) {
}
