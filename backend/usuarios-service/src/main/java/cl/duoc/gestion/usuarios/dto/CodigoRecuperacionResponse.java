package cl.duoc.gestion.usuarios.dto;

/**
 * Respuesta del paso 1. Como el proyecto no envía correos reales, el código viaja en la respuesta
 * (simula el mensaje que llegaría al correo). En producción solo se enviaría por correo.
 */
public record CodigoRecuperacionResponse(String mensaje, String codigo, int minutosDeValidez) {
}
