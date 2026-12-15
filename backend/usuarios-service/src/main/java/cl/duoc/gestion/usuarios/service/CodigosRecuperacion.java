package cl.duoc.gestion.usuarios.service;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

/**
 * Guarda en memoria los códigos de recuperación de contraseña. Cada código dura 10 minutos,
 * se puede probar hasta 5 veces y se borra al usarse. Si el servicio se reinicia, se pierden.
 */
@Component
public class CodigosRecuperacion {

    public static final int MINUTOS_DE_VALIDEZ = 10;
    public static final int INTENTOS_MAXIMOS = 5;

    private record Codigo(String valor, long expira, int intentos) {
    }

    private final Map<String, Codigo> codigos = new ConcurrentHashMap<>();
    private final SecureRandom azar = new SecureRandom();
    private final LongSupplier reloj;

    public CodigosRecuperacion() {
        this(System::currentTimeMillis);
    }

    /** El reloj se inyecta para poder probar la expiración sin esperar. */
    CodigosRecuperacion(LongSupplier reloj) {
        this.reloj = reloj;
    }

    /** Crea un código de 6 dígitos para ese correo (reemplaza al anterior). */
    public String generar(String correo) {
        String valor = String.format("%06d", azar.nextInt(1_000_000));
        codigos.put(clave(correo), new Codigo(valor, reloj.getAsLong() + MINUTOS_DE_VALIDEZ * 60_000L, 0));
        return valor;
    }

    /** true si el código es correcto y no venció. Al acertar se consume; al fallar 5 veces se invalida. */
    public boolean consumir(String correo, String intento) {
        String k = clave(correo);
        Codigo c = codigos.get(k);
        if (c == null || reloj.getAsLong() > c.expira()) {
            codigos.remove(k);
            return false;
        }
        if (c.valor().equals(intento == null ? "" : intento.trim())) {
            codigos.remove(k);
            return true;
        }
        if (c.intentos() + 1 >= INTENTOS_MAXIMOS) codigos.remove(k);
        else codigos.put(k, new Codigo(c.valor(), c.expira(), c.intentos() + 1));
        return false;
    }

    private static String clave(String correo) {
        return correo.trim().toLowerCase();
    }
}
