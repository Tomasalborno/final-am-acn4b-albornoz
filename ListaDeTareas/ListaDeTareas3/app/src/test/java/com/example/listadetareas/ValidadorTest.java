package com.example.listadetareas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Pruebas unitarias de las validaciones de los formularios. */
public class ValidadorTest {

    @Test
    public void emailValido_aceptaFormatosComunes() {
        assertTrue(Validador.emailValido("ana.perez@mail.com"));
        assertTrue(Validador.emailValido("  a+b@sub.dominio.com.ar  "));
    }

    @Test
    public void emailValido_rechazaFormatosIncorrectos() {
        assertFalse(Validador.emailValido("ana@"));
        assertFalse(Validador.emailValido("ana@mail"));
        assertFalse(Validador.emailValido("a b@c.com"));
        assertFalse(Validador.emailValido(""));
        assertFalse(Validador.emailValido(null));
    }

    @Test
    public void passwordValida_exigeSeisCaracteres() {
        assertTrue(Validador.passwordValida("123456"));
        assertFalse(Validador.passwordValida("12345"));
        assertFalse(Validador.passwordValida(null));
    }

    @Test
    public void nombreValido_exigeDosLetrasSinContarEspacios() {
        assertTrue(Validador.nombreValido("Al"));
        assertFalse(Validador.nombreValido(" A "));
        assertFalse(Validador.nombreValido(null));
    }

    @Test
    public void nombreDesdeEmail_usaLaParteAnteriorALaArroba() {
        assertEquals("ana.perez", Validador.nombreDesdeEmail("ana.perez@x.com"));
        assertEquals("", Validador.nombreDesdeEmail(""));
    }
}
