package com.hygeonix.AcreditaTech.validacion;

import java.util.regex.Pattern;

/**
 * Reglas de validación de AcreditaTech, traducidas de seguridad/validaciones.js
 * del backend. TODOS los servicios usan esta clase: así cada regla se cambia en
 * un solo lugar.
 *
 * Cada método regresa true si el dato cumple la regla. Los mensajes de error para
 * la pantalla están en {@link Validador} (que usa estas mismas reglas).
 */
public final class Validaciones {

    /** Nombre: solo letras (con acentos, ñ y ü) y espacios, de 5 a 25 caracteres. */
    static final Pattern REGLA_NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{5,25}$");

    /**
     * Correo: solo @gmail.com, @outlook.com o @hotmail.com, máximo 50 caracteres.
     * Antes del @ solo se aceptan letras, números y los símbolos . _ % + -
     */
    static final Pattern REGLA_CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+\\-]+@(gmail|outlook|hotmail)\\.com$", Pattern.CASE_INSENSITIVE);
    public static final int CORREO_MAX = 50;

    /** Teléfono: 10 dígitos que empiezan con 55. */
    static final Pattern REGLA_TELEFONO = Pattern.compile("^55\\d{8}$");

    /**
     * Contraseña: de 8 a 20 caracteres ASCII visibles (sin espacios), con al menos
     * una minúscula, una mayúscula, un número y un símbolo.
     */
    static final Pattern REGLA_CONTRASENA = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[\\x21-\\x7E]{8,20}$");

    /**
     * CURP: 4 letras, fecha (AAMMDD), sexo (H/M/X), 2 letras de estado,
     * 3 consonantes internas, 1 homoclave (letra o número) y 1 dígito verificador.
     */
    static final Pattern REGLA_CURP = Pattern.compile(
            "^[A-Z]{4}\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])[HMX][A-Z]{2}[B-DF-HJ-NP-TV-Z]{3}[A-Z0-9]\\d$");

    /** Las fotos de perfil pesan máximo 2 MB (2 * 1024 * 1024 bytes). */
    public static final int FOTO_MAX_BYTES = 2 * 1024 * 1024;

    /** Primeros bytes ("firma") de un archivo PNG. */
    private static final int[] FIRMA_PNG = {0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    private Validaciones() { }

    /** En JS revisaba typeof v === 'string'; en Java basta con que no sea null. */
    public static boolean esTexto(String v) {
        return v != null;
    }

    public static boolean esNombre(String v) {
        return esTexto(v) && REGLA_NOMBRE.matcher(v.trim()).matches();
    }

    public static boolean esCorreoValido(String v) {
        return esTexto(v) && v.trim().length() <= CORREO_MAX
                && REGLA_CORREO.matcher(v.trim()).matches();
    }

    public static boolean esTelefono55(String v) {
        return esTexto(v) && REGLA_TELEFONO.matcher(v).matches();
    }

    public static boolean esContrasena(String v) {
        return esTexto(v) && REGLA_CONTRASENA.matcher(v).matches();
    }

    public static boolean esCurp(String v) {
        return esTexto(v) && REGLA_CURP.matcher(v.trim().toUpperCase()).matches();
    }

    /** Id numérico positivo (como un INTEGER de la base de datos). */
    public static boolean esIdValido(Integer v) {
        return v != null && v > 0;
    }

    /**
     * Imagen real: revisa los primeros bytes del archivo (su "firma"), no solo el
     * tipo que dice traer, que cualquiera puede falsificar.
     */
    public static boolean esImagenReal(byte[] bytes, String tipo) {
        if (bytes == null) return false;
        if ("image/jpeg".equals(tipo)) {
            return bytes.length > 3
                    && (bytes[0] & 0xff) == 0xff
                    && (bytes[1] & 0xff) == 0xd8
                    && (bytes[2] & 0xff) == 0xff;
        }
        if ("image/png".equals(tipo)) {
            if (bytes.length <= 8) return false;
            for (int i = 0; i < FIRMA_PNG.length; i++) {
                if ((bytes[i] & 0xff) != FIRMA_PNG[i]) return false;
            }
            return true;
        }
        return false;
    }
}
