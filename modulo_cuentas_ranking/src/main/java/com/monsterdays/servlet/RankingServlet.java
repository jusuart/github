package com.monsterdays.servlet;

import com.monsterdays.dao.PuntajeDAO;
import com.monsterdays.modelo.Puntaje;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** Ranking público (GET) por mapa, misión y dificultad. Los parámetros inválidos se ignoran. */
@WebServlet(name = "RankingServlet", urlPatterns = "/ranking")
public class RankingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final int POSICIONES = 10;

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String mapa = solicitud.getParameter("mapa");
        if (mapa == null || !Puntaje.MAPAS.contains(mapa)) {
            mapa = "base";
        }
        String dificultad = solicitud.getParameter("dificultad");
        if (dificultad == null || !Puntaje.DIFICULTADES.contains(dificultad)) {
            dificultad = "normal";
        }
        int nivel = Puntaje.NIVEL_MINIMO;
        try {
            int pedido = Integer.parseInt(solicitud.getParameter("nivel"));
            if (pedido >= Puntaje.NIVEL_MINIMO && pedido <= Puntaje.NIVEL_MAXIMO) {
                nivel = pedido;
            }
        } catch (NumberFormatException e) {
            // Sin nivel o no numérico: se usa la misión 1 por defecto.
        }
        try {
            SesionJugador.trasladarMensajes(solicitud);
            solicitud.setAttribute("mapa", mapa);
            solicitud.setAttribute("nivel", nivel);
            solicitud.setAttribute("dificultad", dificultad);
            solicitud.setAttribute("ranking", new PuntajeDAO().consultarRanking(mapa, nivel, dificultad, POSICIONES));
            solicitud.getRequestDispatcher("/WEB-INF/jsp/ranking.jsp").forward(solicitud, respuesta);
        } catch (SQLException e) {
            throw new ServletException("No se pudo consultar el ranking.", e);
        }
    }
}
