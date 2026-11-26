package com.monsterdays.modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Puntaje de una partida ganada (tabla puntaje). Valida sus datos en los setters. */
public final class Puntaje {

    /** Mapas permitidos (coinciden con el CHECK de la tabla). */
    public static final List<String> MAPAS = List.of("base", "infernal");
    /** Dificultades permitidas (coinciden con el CHECK de la tabla). */
    public static final List<String> DIFICULTADES = List.of("facil", "normal", "dificil");
    public static final int NIVEL_MINIMO = 1;
    public static final int NIVEL_MAXIMO = 4;
    public static final int TIEMPO_MAXIMO = 7200;
    public static final int ESTRELLAS_MINIMAS = 1;
    public static final int ESTRELLAS_MAXIMAS = 3;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int idPuntaje;
    private int idJugador;
    private String mapa;
    private int nivel;
    private String dificultad;
    private int tiempoSegundos;
    private int estrellas;
    private LocalDateTime fechaRegistro;

    public Puntaje() {
    }

    /** @throws IllegalArgumentException si algún dato está fuera de rango */
    public Puntaje(int idJugador, String mapa, int nivel, String dificultad,
            int tiempoSegundos, int estrellas) {
        setIdJugador(idJugador);
        setMapa(mapa);
        setNivel(nivel);
        setDificultad(dificultad);
        setTiempoSegundos(tiempoSegundos);
        setEstrellas(estrellas);
    }

    /**
     * Convierte segundos a texto m:ss (ej. 125 → "2:05").
     *
     * @param segundos duración en segundos
     */
    public static String formatearTiempo(int segundos) {
        return (segundos / 60) + ":" + String.format("%02d", segundos % 60);
    }

    public int getIdPuntaje() {
        return idPuntaje;
    }

    public void setIdPuntaje(int idPuntaje) {
        this.idPuntaje = idPuntaje;
    }

    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        if (idJugador <= 0) {
            throw new IllegalArgumentException("El jugador no es válido.");
        }
        this.idJugador = idJugador;
    }

    public String getMapa() {
        return mapa;
    }

    /** @throws IllegalArgumentException si el mapa no es 'base' ni 'infernal' */
    public void setMapa(String mapa) {
        if (mapa == null || !MAPAS.contains(mapa)) {
            throw new IllegalArgumentException("El mapa debe ser base o infernal.");
        }
        this.mapa = mapa;
    }

    public int getNivel() {
        return nivel;
    }

    /** @throws IllegalArgumentException si la misión no está entre 1 y 4 */
    public void setNivel(int nivel) {
        if (nivel < NIVEL_MINIMO || nivel > NIVEL_MAXIMO) {
            throw new IllegalArgumentException("La misión debe estar entre 1 y 4.");
        }
        this.nivel = nivel;
    }

    public String getDificultad() {
        return dificultad;
    }

    /** @throws IllegalArgumentException si la dificultad no es facil, normal o dificil */
    public void setDificultad(String dificultad) {
        if (dificultad == null || !DIFICULTADES.contains(dificultad)) {
            throw new IllegalArgumentException("La dificultad debe ser fácil, normal o difícil.");
        }
        this.dificultad = dificultad;
    }

    public int getTiempoSegundos() {
        return tiempoSegundos;
    }

    /** @throws IllegalArgumentException si el tiempo no está entre 1 y 7200 segundos */
    public void setTiempoSegundos(int tiempoSegundos) {
        if (tiempoSegundos < 1 || tiempoSegundos > TIEMPO_MAXIMO) {
            throw new IllegalArgumentException("El tiempo debe estar entre 1 y 7200 segundos.");
        }
        this.tiempoSegundos = tiempoSegundos;
    }

    public int getEstrellas() {
        return estrellas;
    }

    /** @throws IllegalArgumentException si las estrellas no están entre 1 y 3 */
    public void setEstrellas(int estrellas) {
        if (estrellas < ESTRELLAS_MINIMAS || estrellas > ESTRELLAS_MAXIMAS) {
            throw new IllegalArgumentException("Las estrellas deben estar entre 1 y 3.");
        }
        this.estrellas = estrellas;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    /** @return tiempo con formato m:ss para mostrar en las vistas */
    public String getTiempoTexto() {
        return formatearTiempo(tiempoSegundos);
    }

    /** @return fecha con formato dd/MM/yyyy HH:mm para mostrar en las vistas */
    public String getFechaTexto() {
        return fechaRegistro == null ? "" : fechaRegistro.format(FORMATO_FECHA);
    }
}
