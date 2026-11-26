package com.monsterdays.modelo;

/** Una fila del ranking: el mejor resultado de un jugador en un mapa, misión y dificultad. */
public final class FilaRanking {

    private final int posicion;
    private final String nombreUsuario;
    private final int mejorTiempo;
    private final int estrellas;
    private final int partidas;

    public FilaRanking(int posicion, String nombreUsuario, int mejorTiempo, int estrellas, int partidas) {
        this.posicion = posicion;
        this.nombreUsuario = nombreUsuario;
        this.mejorTiempo = mejorTiempo;
        this.estrellas = estrellas;
        this.partidas = partidas;
    }

    public int getPosicion() {
        return posicion;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public int getMejorTiempo() {
        return mejorTiempo;
    }

    /** @return mayor cantidad de estrellas que el jugador logró en esa categoría */
    public int getEstrellas() {
        return estrellas;
    }

    public int getPartidas() {
        return partidas;
    }

    /** @return mejor tiempo con formato m:ss */
    public String getTiempoTexto() {
        return Puntaje.formatearTiempo(mejorTiempo);
    }
}
