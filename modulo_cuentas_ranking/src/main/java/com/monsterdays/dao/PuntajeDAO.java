package com.monsterdays.dao;

import com.monsterdays.conexion.ConexionBD;
import com.monsterdays.modelo.FilaRanking;
import com.monsterdays.modelo.Puntaje;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de la tabla puntaje: registro de partidas y consulta del ranking. */
public class PuntajeDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO puntaje (id_jugador, mapa, nivel, dificultad, tiempo_segundos, estrellas) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    /** Mejor tiempo de cada jugador en la categoría; menor tiempo = mejor posición. */
    private static final String SQL_RANKING =
            "SELECT j.nombre_usuario, MIN(p.tiempo_segundos) AS mejor_tiempo, "
            + "MAX(p.estrellas) AS mejores_estrellas, COUNT(*) AS partidas "
            + "FROM puntaje p INNER JOIN jugador j ON j.id_jugador = p.id_jugador "
            + "WHERE p.mapa = ? AND p.nivel = ? AND p.dificultad = ? "
            + "GROUP BY j.id_jugador, j.nombre_usuario "
            + "ORDER BY mejor_tiempo ASC, j.nombre_usuario ASC "
            + "LIMIT ?";

    private static final String SQL_POR_JUGADOR =
            "SELECT id_puntaje, id_jugador, mapa, nivel, dificultad, tiempo_segundos, estrellas, "
            + "fecha_registro FROM puntaje WHERE id_jugador = ? "
            + "ORDER BY fecha_registro DESC, id_puntaje DESC LIMIT ?";

    /**
     * Registra un puntaje.
     *
     * @param puntaje puntaje ya validado
     * @return id generado
     * @throws SQLException si falla la base de datos
     */
    public int insertar(Puntaje puntaje) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, puntaje.getIdJugador());
            sentencia.setString(2, puntaje.getMapa());
            sentencia.setInt(3, puntaje.getNivel());
            sentencia.setString(4, puntaje.getDificultad());
            sentencia.setInt(5, puntaje.getTiempoSegundos());
            sentencia.setInt(6, puntaje.getEstrellas());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el id del puntaje registrado.");
                }
                return claves.getInt(1);
            }
        }
    }

    /**
     * Consulta el ranking de un mapa, misión y dificultad.
     *
     * @param limite cantidad máxima de posiciones (ej. 10)
     * @return filas ordenadas del mejor al peor tiempo
     * @throws SQLException si falla la base de datos
     */
    public List<FilaRanking> consultarRanking(String mapa, int nivel, String dificultad, int limite)
            throws SQLException {
        List<FilaRanking> ranking = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_RANKING)) {
            sentencia.setString(1, mapa);
            sentencia.setInt(2, nivel);
            sentencia.setString(3, dificultad);
            sentencia.setInt(4, limite);
            try (ResultSet resultado = sentencia.executeQuery()) {
                int posicion = 1;
                while (resultado.next()) {
                    ranking.add(new FilaRanking(posicion++,
                            resultado.getString("nombre_usuario"),
                            resultado.getInt("mejor_tiempo"),
                            resultado.getInt("mejores_estrellas"),
                            resultado.getInt("partidas")));
                }
            }
        }
        return ranking;
    }

    /**
     * Consulta las últimas partidas de un jugador.
     *
     * @param limite cantidad máxima de partidas
     * @throws SQLException si falla la base de datos
     */
    public List<Puntaje> consultarPorJugador(int idJugador, int limite) throws SQLException {
        List<Puntaje> puntajes = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_JUGADOR)) {
            sentencia.setInt(1, idJugador);
            sentencia.setInt(2, limite);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    Puntaje puntaje = new Puntaje();
                    puntaje.setIdPuntaje(resultado.getInt("id_puntaje"));
                    puntaje.setIdJugador(resultado.getInt("id_jugador"));
                    puntaje.setMapa(resultado.getString("mapa"));
                    puntaje.setNivel(resultado.getInt("nivel"));
                    puntaje.setDificultad(resultado.getString("dificultad"));
                    puntaje.setTiempoSegundos(resultado.getInt("tiempo_segundos"));
                    puntaje.setEstrellas(resultado.getInt("estrellas"));
                    Timestamp fecha = resultado.getTimestamp("fecha_registro");
                    if (fecha != null) {
                        puntaje.setFechaRegistro(fecha.toLocalDateTime());
                    }
                    puntajes.add(puntaje);
                }
            }
        }
        return puntajes;
    }
}
