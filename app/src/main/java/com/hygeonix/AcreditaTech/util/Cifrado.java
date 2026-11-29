package com.hygeonix.AcreditaTech.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public final class Cifrado {

    private static final String CLAVE_FIRMA = "acreditatech-clave-firma-local";
    private static final SecureRandom AZAR = new SecureRandom();

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Cifrado() { }

    // Protege una contraseña para no guardarla tal cual. Le agrega un pedazo al azar, la revuelve de una
    // forma que no se puede regresar y guarda las dos cosas juntas.
    public static String cifrar(String contrasena) {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        String salHex = hex(sal);
        return salHex + ":" + sha256(salHex + contrasena);
    }

    // Revisa si la contraseña que escribió el usuario es la misma que la guardada. La revuelve igual que
    // cuando se guardó y compara los resultados.
    public static boolean comparar(String contrasena, String cifrada) {
        if (contrasena == null || cifrada == null) return false;
        int dosPuntos = cifrada.indexOf(':');
        if (dosPuntos < 0) return false;
        String salHex = cifrada.substring(0, dosPuntos);
        String esperado = cifrada.substring(dosPuntos + 1);
        return MessageDigest.isEqual(
                sha256(salHex + contrasena).getBytes(StandardCharsets.UTF_8),
                esperado.getBytes(StandardCharsets.UTF_8));
    }

    // Crea una firma a partir de un texto usando una clave secreta de la app. Sirve para comprobar que una
    // constancia es auténtica.
    public static String firmar(String texto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CLAVE_FIRMA.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return hex(mac.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 no disponible", e);
        }
    }

    // Crea un texto al azar del tamaño que se pide. Se usa para las llaves de sesión.
    public static String azarHex(int n) {
        byte[] bytes = new byte[n];
        AZAR.nextBytes(bytes);
        return hex(bytes);
    }

    // Revuelve un texto de una forma que no se puede regresar y lo devuelve como letras y números.
    private static String sha256(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    // Convierte un montón de datos en un texto con letras y números.
    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
