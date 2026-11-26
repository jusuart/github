package com.monsterdays.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Protección de contraseñas con PBKDF2-HMAC-SHA256 y sal aleatoria.
 * La contraseña nunca se guarda: solo se almacenan el hash y la sal (en hexadecimal).
 */
public final class ClaveSegura {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 120_000;
    private static final int BITS_HASH = 256;
    private static final int BYTES_SAL = 16;
    private static final int LONGITUD_MINIMA = 8;
    private static final int LONGITUD_MAXIMA = 64;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private ClaveSegura() {
        // Clase utilitaria: no se instancia.
    }

    /** @return sal aleatoria de 16 bytes en hexadecimal (32 caracteres) */
    public static String generarSal() {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        return HexFormat.of().formatHex(sal);
    }

    /**
     * Calcula el hash de una contraseña con la sal indicada.
     *
     * @param clave contraseña en texto plano
     * @param salHex sal en hexadecimal
     * @return hash en hexadecimal (64 caracteres)
     */
    public static String calcularHash(String clave, String salHex) {
        PBEKeySpec especificacion = new PBEKeySpec(
                clave.toCharArray(), HexFormat.of().parseHex(salHex), ITERACIONES, BITS_HASH);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITMO)
                    .generateSecret(especificacion).getEncoded();
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("No se pudo calcular el hash de la contraseña.", e);
        } finally {
            especificacion.clearPassword();
        }
    }

    /**
     * Comprueba una contraseña contra el hash guardado.
     * Usa una comparación de tiempo constante para no filtrar información.
     *
     * @return true si la contraseña coincide
     */
    public static boolean verificar(String clave, String salHex, String hashGuardado) {
        if (clave == null || salHex == null || hashGuardado == null) {
            return false;
        }
        String calculado = calcularHash(clave, salHex);
        return MessageDigest.isEqual(
                calculado.getBytes(StandardCharsets.UTF_8),
                hashGuardado.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Valida la política de contraseñas: de 8 a 64 caracteres con al menos una letra y un número.
     *
     * @throws IllegalArgumentException si no cumple la política
     */
    public static void validarFormato(String clave) {
        boolean tieneLetra = false;
        boolean tieneNumero = false;
        if (clave != null) {
            for (int i = 0; i < clave.length(); i++) {
                char caracter = clave.charAt(i);
                tieneLetra = tieneLetra || Character.isLetter(caracter);
                tieneNumero = tieneNumero || Character.isDigit(caracter);
            }
        }
        if (clave == null || clave.length() < LONGITUD_MINIMA || clave.length() > LONGITUD_MAXIMA
                || !tieneLetra || !tieneNumero) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener de 8 a 64 caracteres, con al menos una letra y un número.");
        }
    }
}
