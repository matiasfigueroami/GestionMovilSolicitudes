package cl.duoc.gestion.usuarios.service;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas unitarias del código de recuperación (no levantan Spring ni base de datos). */
class CodigosRecuperacionTest {

    private final AtomicLong ahora = new AtomicLong(1_000_000L);
    private final CodigosRecuperacion codigos = new CodigosRecuperacion(ahora::get);

    @Test
    void elCodigoTieneSeisDigitos() {
        assertTrue(codigos.generar("a@demo.cl").matches("\\d{6}"));
    }

    @Test
    void unCodigoCorrectoSirveUnaSolaVez() {
        String c = codigos.generar("a@demo.cl");
        assertTrue(codigos.consumir("A@demo.cl", c));
        assertFalse(codigos.consumir("a@demo.cl", c));
    }

    @Test
    void unCodigoIncorrectoSeRechaza() {
        codigos.generar("a@demo.cl");
        assertFalse(codigos.consumir("a@demo.cl", "abc"));
    }

    @Test
    void elCodigoVenceALosDiezMinutos() {
        String c = codigos.generar("a@demo.cl");
        ahora.addAndGet((CodigosRecuperacion.MINUTOS_DE_VALIDEZ * 60_000L) + 1);
        assertFalse(codigos.consumir("a@demo.cl", c));
    }

    @Test
    void despuesDeCincoIntentosFallidosElCodigoSeInvalida() {
        String c = codigos.generar("a@demo.cl");
        for (int i = 0; i < CodigosRecuperacion.INTENTOS_MAXIMOS; i++) {
            assertFalse(codigos.consumir("a@demo.cl", "x"));
        }
        assertFalse(codigos.consumir("a@demo.cl", c));
        assertEquals(6, c.length());
    }
}
