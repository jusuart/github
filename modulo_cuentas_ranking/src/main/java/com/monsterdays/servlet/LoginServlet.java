package com.monsterdays.servlet;

import com.monsterdays.dao.JugadorDAO;
import com.monsterdays.modelo.Jugador;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/** Inicio de sesión. GET: formulario. POST: verifica usuario y contraseña. */
@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VISTA = "/WEB-INF/jsp/login.jsp";

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        SesionJugador.trasladarMensajes(solicitud);
        solicitud.getRequestDispatcher(VISTA).forward(solicitud, respuesta);
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String nombre = solicitud.getParameter("nombreUsuario");
        String clave = solicitud.getParameter("clave");
        try {
            Optional<Jugador> jugador = new JugadorDAO().autenticar(nombre, clave);
            if (jugador.isEmpty()) {
                // Mensaje genérico: no revela si falló el usuario o la contraseña.
                solicitud.setAttribute("error", "Usuario o contraseña incorrectos.");
                solicitud.setAttribute("nombreUsuario", nombre);
                solicitud.getRequestDispatcher(VISTA).forward(solicitud, respuesta);
                return;
            }
            SesionJugador.iniciar(solicitud, jugador.get());
            SesionJugador.avisar(solicitud, SesionJugador.ATRIBUTO_MENSAJE,
                    "Sesión iniciada. ¡Hola, " + jugador.get().getNombreUsuario() + "!");
            respuesta.sendRedirect(solicitud.getContextPath() + "/perfil");
        } catch (SQLException e) {
            throw new ServletException("No se pudo iniciar la sesión.", e);
        }
    }
}
