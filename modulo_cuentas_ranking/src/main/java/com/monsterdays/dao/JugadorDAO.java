package com.monsterdays.dao;

import com.monsterdays.conexion.ConexionBD;
import com.monsterdays.modelo.Jugador;
import com.monsterdays.seguridad.ClaveSegura;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

/** Acceso a datos de la tabla jugador: registro con contraseña protegida e inicio de sesión. */
public class JugadorDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO jugador (nombre_usuario, correo, clave_hash, sal) VALUES (?, ?, ?, ?)";
    private static final String SQL_POR_NOMBRE =
            "SELECT id_jugador, nombre_usuario, correo, fecha_registro, clave_hash, sal "
            + "FROM jugador WHERE nombre_usuario = ?";
    private static final String SQL_POR_ID =
            "SELECT id_jugador, nombre_usuario, correo, fecha_registro FROM jugador WHERE id_jugador = ?";

    /** Sal falsa para que tardar lo mismo aunque el usuario no exista (evita adivinar usuarios). */
    private static final String SAL_FALSA = ClaveSegura.generarSal();

    /**
     * Registra un jugador guardando solo el hash y la sal de su contraseña.
     *
     * @param jugador datos ya validados del jugador
     * @param clave contraseña en texto plano (ya validada con ClaveSegura.validarFormato)
     * @return id generado
     * @throws java.sql.SQLIntegrityConstraintViolationException si el nombre o correo ya existen
     * @throws SQLException si falla la base de datos
     */
    public int insertar(Jugador jugador, String clave) throws SQLException {
        String sal = ClaveSegura.generarSal();
        String hash = ClaveSegura.calcularHash(clave, sal);
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, jugador.getNombreUsuario());
            sentencia.setString(2, jugador.getCorreo());
            sentencia.setString(3, hash);
            sentencia.setString(4, sal);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new SQLException("No se obtuvo el id del jugador registrado.");
                }
                return claves.getInt(1);
            }
        }
    }

    /**
     * Verifica nombre de usuario y contraseña.
     *
     * @return el jugador si las credenciales son correctas; vacío en caso contrario
     * @throws SQLException si falla la base de datos
     */
    public Optional<Jugador> autenticar(String nombreUsuario, String clave) throws SQLException {
        if (nombreUsuario == null || clave == null) {
            return Optional.empty();
        }
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_NOMBRE)) {
            sentencia.setString(1, nombreUsuario.trim());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    ClaveSegura.calcularHash(clave, SAL_FALSA);
                    return Optional.empty();
                }
                String hash = resultado.getString("clave_hash");
                String sal = resultado.getString("sal");
                if (hash == null || sal == null) {
                    // Jugador de ejemplo sin contraseña: no puede iniciar sesión.
                    ClaveSegura.calcularHash(clave, SAL_FALSA);
                    return Optional.empty();
                }
                if (!ClaveSegura.verificar(clave, sal, hash)) {
                    return Optional.empty();
                }
                return Optional.of(mapear(resultado));
            }
        }
    }

    /**
     * Busca un jugador por su id.
     *
     * @throws SQLException si falla la base de datos
     */
    public Optional<Jugador> consultarPorId(int idJugador) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_ID)) {
            sentencia.setInt(1, idJugador);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapear(resultado)) : Optional.empty();
            }
        }
    }

    /** Convierte la fila actual del ResultSet en un Jugador. */
    private Jugador mapear(ResultSet resultado) throws SQLException {
        Jugador jugador = new Jugador();
        jugador.setIdJugador(resultado.getInt("id_jugador"));
        jugador.setNombreUsuario(resultado.getString("nombre_usuario"));
        jugador.setCorreo(resultado.getString("correo"));
        Timestamp fecha = resultado.getTimestamp("fecha_registro");
        if (fecha != null) {
            jugador.setFechaRegistro(fecha.toLocalDateTime());
        }
        return jugador;
    }
}
