package com.monsterdays.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Cierre de sesión. Solo por POST con token CSRF; GET redirige al ranking sin cerrar nada. */
@WebServlet(name = "SalirServlet", urlPatterns = "/salir")
public class SalirServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        respuesta.sendRedirect(solicitud.getContextPath() + "/ranking");
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        if (!SesionJugador.tokenValido(solicitud)) {
            respuesta.sendError(HttpServletResponse.SC_FORBIDDEN, "Token de seguridad inválido.");
            return;
        }
        SesionJugador.cerrar(solicitud);
        SesionJugador.avisar(solicitud, SesionJugador.ATRIBUTO_MENSAJE, "Sesión cerrada.");
        respuesta.sendRedirect(solicitud.getContextPath() + "/login");
    }
}
