package com.monsterdays.servlet;

import com.monsterdays.dao.JugadorDAO;
import com.monsterdays.dao.PuntajeDAO;
import com.monsterdays.modelo.Jugador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/** Perfil del jugador autenticado (ruta privada): sus datos y sus últimas partidas. */
@WebServlet(name = "PerfilServlet", urlPatterns = "/perfil")
public class PerfilServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int ULTIMAS_PARTIDAS = 10;

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        try {
            int idJugador = SesionJugador.idActivo(solicitud);
            Optional<Jugador> jugador = new JugadorDAO().consultarPorId(idJugador);
            if (jugador.isEmpty()) {
                // La cuenta ya no existe: se cierra la sesión.
                SesionJugador.cerrar(solicitud);
                SesionJugador.avisar(solicitud, SesionJugador.ATRIBUTO_ERROR, "La cuenta ya no existe.");
                respuesta.sendRedirect(solicitud.getContextPath() + "/login");
                return;
            }
            SesionJugador.trasladarMensajes(solicitud);
            solicitud.setAttribute("jugador", jugador.get());
            solicitud.setAttribute("puntajes", new PuntajeDAO().consultarPorJugador(idJugador, ULTIMAS_PARTIDAS));
            solicitud.getRequestDispatcher("/WEB-INF/jsp/perfil.jsp").forward(solicitud, respuesta);
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el perfil.", e);
        }
    }
}
