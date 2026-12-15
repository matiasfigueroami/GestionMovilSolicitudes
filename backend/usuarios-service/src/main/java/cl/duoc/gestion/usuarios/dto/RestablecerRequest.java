package cl.duoc.gestion.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Paso 2 de la recuperación: el código recibido y la nueva contraseña. */
public record RestablecerRequest(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String correo,

        @NotBlank(message = "El código es obligatorio")
        String codigo,

        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String nuevaPassword
) {
}
