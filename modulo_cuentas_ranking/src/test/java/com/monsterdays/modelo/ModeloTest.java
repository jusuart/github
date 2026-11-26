package com.monsterdays.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/** Pruebas unitarias de las validaciones de Jugador y Puntaje (no requieren base de datos). */
class ModeloTest {

    @Test
    void jugadorValidoNormalizaElCorreo() {
        Jugador jugador = new Jugador("heroe_01", "Heroe@Correo.com");
        assertEquals("heroe_01", jugador.getNombreUsuario());
        assertEquals("heroe@correo.com", jugador.getCorreo());
    }

    @Test
    void jugadorRechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> new Jugador("a!", "heroe@correo.com"));
        assertThrows(IllegalArgumentException.class, () -> new Jugador("heroe_01", "sin-arroba"));
        assertThrows(IllegalArgumentException.class, () -> new Jugador(null, null));
    }

    @Test
    void puntajeValidoYFormatoDeTiempo() {
        Puntaje puntaje = new Puntaje(1, "base", 2, "normal", 125, 3);
        assertEquals("2:05", puntaje.getTiempoTexto());
        assertEquals("0:09", Puntaje.formatearTiempo(9));
    }

    @Test
    void puntajeRechazaValoresFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "luna", 1, "normal", 100, 3));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "base", 5, "normal", 100, 3));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "base", 1, "insana", 100, 3));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "base", 1, "normal", 0, 3));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "base", 1, "normal", 7201, 3));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(1, "base", 1, "normal", 100, 4));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(0, "base", 1, "normal", 100, 3));
    }
}
