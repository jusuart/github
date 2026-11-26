package com.monsterdays.seguridad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias de ClaveSegura (no requieren base de datos). */
class ClaveSeguraTest {

    @Test
    void verificaUnaClaveCorrecta() {
        String sal = ClaveSegura.generarSal();
        String hash = ClaveSegura.calcularHash("Dragon2026", sal);
        assertTrue(ClaveSegura.verificar("Dragon2026", sal, hash));
    }

    @Test
    void rechazaUnaClaveIncorrecta() {
        String sal = ClaveSegura.generarSal();
        String hash = ClaveSegura.calcularHash("Dragon2026", sal);
        assertFalse(ClaveSegura.verificar("dragon2026", sal, hash));
    }

    @Test
    void lasSalesSonDistintasYElHashTiene64Caracteres() {
        String sal1 = ClaveSegura.generarSal();
        String sal2 = ClaveSegura.generarSal();
        assertNotEquals(sal1, sal2);
        assertEquals(32, sal1.length());
        assertEquals(64, ClaveSegura.calcularHash("Dragon2026", sal1).length());
        assertNotEquals(ClaveSegura.calcularHash("Dragon2026", sal1),
                ClaveSegura.calcularHash("Dragon2026", sal2));
    }

    @Test
    void verificarConDatosNulosDevuelveFalso() {
        assertFalse(ClaveSegura.verificar(null, "aa", "bb"));
        assertFalse(ClaveSegura.verificar("clave1234", null, "bb"));
        assertFalse(ClaveSegura.verificar("clave1234", "aa", null));
    }

    @Test
    void validaLaPoliticaDeContrasenas() {
        ClaveSegura.validarFormato("abc12345");
        assertThrows(IllegalArgumentException.class, () -> ClaveSegura.validarFormato("abc1"));
        assertThrows(IllegalArgumentException.class, () -> ClaveSegura.validarFormato("sololetras"));
        assertThrows(IllegalArgumentException.class, () -> ClaveSegura.validarFormato("12345678"));
        assertThrows(IllegalArgumentException.class, () -> ClaveSegura.validarFormato(null));
    }
}
