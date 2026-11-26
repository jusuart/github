package com.monsterdays.filtro;

import com.monsterdays.servlet.SesionJugador;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

/**
 * Filtro de todas las solicitudes: fija UTF-8, agrega cabeceras de seguridad y
 * exige sesión iniciada en las rutas privadas (/perfil y /puntaje).
 */
@WebFilter(filterName = "FiltroSesion", urlPatterns = "/*")
public class FiltroSesion implements Filter {

    private static final Set<String> RUTAS_PRIVADAS = Set.of("/perfil", "/puntaje");

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest http = (HttpServletRequest) solicitud;
        HttpServletResponse httpRespuesta = (HttpServletResponse) respuesta;

        http.setCharacterEncoding("UTF-8");
        httpRespuesta.setHeader("X-Content-Type-Options", "nosniff");
        httpRespuesta.setHeader("X-Frame-Options", "DENY");

        if (RUTAS_PRIVADAS.contains(http.getServletPath()) && SesionJugador.idActivo(http) == null) {
            SesionJugador.avisar(http, SesionJugador.ATRIBUTO_ERROR, "Inicie sesión para continuar.");
            httpRespuesta.sendRedirect(http.getContextPath() + "/login");
            return;
        }
        cadena.doFilter(solicitud, respuesta);
    }
}
