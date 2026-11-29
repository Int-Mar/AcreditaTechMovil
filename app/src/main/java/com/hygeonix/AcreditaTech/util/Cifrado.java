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

    private Cifrado() { }

    public static String cifrar(String contrasena) {
        byte[] sal = new byte[16];
        AZAR.nextBytes(sal);
        String salHex = hex(sal);
        return salHex + ":" + sha256(salHex + contrasena);
    }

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

    public static String firmar(String texto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(CLAVE_FIRMA.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return hex(mac.doFinal(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("HmacSHA256 no disponible", e);
        }
    }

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
