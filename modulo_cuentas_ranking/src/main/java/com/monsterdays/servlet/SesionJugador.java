package com.monsterdays.servlet;

import com.monsterdays.modelo.Jugador;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;

/** Utilidad para manejar la sesión HTTP del jugador autenticado, los mensajes y el token CSRF. */
public final class SesionJugador {

    public static final String ATRIBUTO_ID = "idJugador";
    public static final String ATRIBUTO_NOMBRE = "nombreUsuario";
    public static final String ATRIBUTO_CSRF = "tokenCsrf";
    public static final String ATRIBUTO_MENSAJE = "mensaje";
    public static final String ATRIBUTO_ERROR = "error";

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private SesionJugador() {
        // Clase utilitaria: no se instancia.
    }

    /**
     * Inicia sesión: descarta la sesión anterior (evita fijación de sesión) y guarda
     * el id, el nombre y un token CSRF nuevo.
     */
    public static void iniciar(HttpServletRequest solicitud, Jugador jugador) {
        HttpSession anterior = solicitud.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession sesion = solicitud.getSession(true);
        sesion.setAttribute(ATRIBUTO_ID, jugador.getIdJugador());
        sesion.setAttribute(ATRIBUTO_NOMBRE, jugador.getNombreUsuario());
        byte[] token = new byte[24];
        ALEATORIO.nextBytes(token);
        sesion.setAttribute(ATRIBUTO_CSRF, HexFormat.of().formatHex(token));
    }

    /** @return id del jugador autenticado, o null si no ha iniciado sesión */
    public static Integer idActivo(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        return sesion == null ? null : (Integer) sesion.getAttribute(ATRIBUTO_ID);
    }

    /** Cierra la sesión del jugador. */
    public static void cerrar(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    /** @return true si el token CSRF del formulario coincide con el de la sesión */
    public static boolean tokenValido(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        String recibido = solicitud.getParameter(ATRIBUTO_CSRF);
        if (sesion == null || recibido == null || sesion.getAttribute(ATRIBUTO_CSRF) == null) {
            return false;
        }
        return MessageDigest.isEqual(
                recibido.getBytes(StandardCharsets.UTF_8),
                ((String) sesion.getAttribute(ATRIBUTO_CSRF)).getBytes(StandardCharsets.UTF_8));
    }

    /** Guarda un mensaje de una sola vez (se muestra tras la redirección y se borra). */
    public static void avisar(HttpServletRequest solicitud, String atributo, String texto) {
        solicitud.getSession(true).setAttribute(atributo, texto);
    }

    /** Pasa los mensajes de la sesión a la solicitud y los borra de la sesión. */
    public static void trasladarMensajes(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null) {
            return;
        }
        for (String atributo : new String[] {ATRIBUTO_MENSAJE, ATRIBUTO_ERROR}) {
            Object valor = sesion.getAttribute(atributo);
            if (valor != null) {
                solicitud.setAttribute(atributo, valor);
                sesion.removeAttribute(atributo);
            }
        }
    }
}
