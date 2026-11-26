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

/**
 * Registro de un puntaje (ruta privada: la protege FiltroSesion).
 * GET: formulario. POST: valida con Puntaje y guarda, con token CSRF.
 */
@WebServlet(name = "PuntajeServlet", urlPatterns = "/puntaje")
public class PuntajeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/jsp/puntaje.jsp";

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.getRequestDispatcher(VISTA).forward(solicitud, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!SesionJugador.tokenValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }
        try {
            Puntaje puntaje = new Puntaje(
                    SesionJugador.idActivo(solicitud),
                    solicitud.getParameter("mapa"),
                    Integer.parseInt(solicitud.getParameter("nivel")),
                    solicitud.getParameter("dificultad"),
                    Integer.parseInt(solicitud.getParameter("tiempo")),
                    Integer.parseInt(solicitud.getParameter("estrellas")));
            new PuntajeDAO().insertar(puntaje);
            SesionJugador.avisar(solicitud, SesionJugador.ATRIBUTO_MENSAJE,
                    "Puntaje registrado: " + puntaje.getTiempoTexto() + " en " + puntaje.getMapa() + ".");
            respuesta.sendRedirect(solicitud.getContextPath() + "/perfil");
        } catch (NumberFormatException e) {
            mostrarError(solicitud, respuesta, "Misión, tiempo y estrellas deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError(solicitud, respuesta, e.getMessage());
        } catch (SQLException e) {
            throw new ServletException("No se pudo registrar el puntaje.", e);
        }
    }

    private void mostrarError(HttpServletRequest solicitud, HttpServletResponse respuesta, String mensaje)
            throws ServletException, IOException {
        solicitud.setAttribute("error", mensaje);
        solicitud.getRequestDispatcher(VISTA).forward(solicitud, respuesta);
    }
}
