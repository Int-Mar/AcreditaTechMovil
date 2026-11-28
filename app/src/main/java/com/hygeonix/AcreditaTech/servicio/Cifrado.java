package com.hygeonix.AcreditaTech.servicio;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Cifrado de contraseñas y firma de la Pre-Constancia.
 *
 * En el backend la contraseña se cifraba con bcrypt. Aquí se usa SHA-256 con una
 * "sal" (texto al azar distinto para cada usuario), que viene incluido en Java.
 * Se guarda como "sal:hash"; nunca se guarda la contraseña en texto plano.
 */
public final class Cifrado {

    /** Clave para firmar las Pre-Constancias (en el backend: CLAVE_FIRMA del .env). */
    private static final String CLAVE_FIRMA = "acreditatech-clave-firma-local";
    private static final SecureRandom AZAR = new SecureRandom();

    private Cifrado() { }

    /** Cifra una contraseña con una sal nueva. Regresa "sal:hash". */
    public static String cifrar(String contrasena) {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        String salHex = hex(sal);
        return salHex + ":" + sha256(salHex + contrasena);
    }

    /** ¿La contraseña escrita corresponde a la cifrada? (en el backend: bcrypt.compare). */
    public static boolean comparar(String contrasena, String cifrada) {
        if (contrasena == null || cifrada == null) return false;
        int dosPuntos = cifrada.indexOf(':');
        if (dosPuntos < 0) return false;
        String salHex = cifrada.substring(0, dosPuntos);
        String esperado = cifrada.substring(dosPuntos + 1);
        // MessageDigest.isEqual compara en tiempo constante
        return MessageDigest.isEqual(
                sha256(salHex + contrasena).getBytes(StandardCharsets.UTF_8),
                esperado.getBytes(StandardCharsets.UTF_8));
    }

    /** Firma HMAC-SHA256 (en el backend: crypto.createHmac("sha256", CLAVE_FIRMA)). */
    public static String firmar(String texto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CLAVE_FIRMA.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return hex(mac.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 no disponible", e);
        }
    }

    /** n bytes al azar en hexadecimal (para tokens y folios). */
    public static String azarHex(int n) {
        byte[] bytes = new byte[n];
        AZAR.nextBytes(bytes);
        return hex(bytes);
    }

    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
