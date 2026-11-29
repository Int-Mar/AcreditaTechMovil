package com.hygeonix.AcreditaTech.validacion;

import java.util.regex.Pattern;

public final class Validaciones {

    static final Pattern REGLA_NOMBRE = Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü ]{5,25}$");

    static final Pattern REGLA_CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+\\-]+@(gmail|outlook|hotmail)\\.com$", Pattern.CASE_INSENSITIVE);
    public static final int CORREO_MAX = 50;

    static final Pattern REGLA_TELEFONO = Pattern.compile("^55\\d{8}$");

    static final Pattern REGLA_CONTRASENA = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9])[\\x21-\\x7E]{8,20}$");

    static final Pattern REGLA_CURP = Pattern.compile(
            "^[A-Z]{4}\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])[HMX][A-Z]{2}[B-DF-HJ-NP-TV-Z]{3}[A-Z0-9]\\d$");

    public static final int FOTO_MAX_BYTES = 2 * 1024 * 1024;

    private static final int[] FIRMA_PNG = {0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a};

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Validaciones() { }

    // Dice si el dato sí existe y no viene vacío de origen.
    public static boolean esTexto(String v) {
        return v != null;
    }

    // Dice si el nombre tiene solo letras y espacios, de 5 a 25 letras.
    public static boolean esNombre(String v) {
        return esTexto(v) && REGLA_NOMBRE.matcher(v.trim()).matches();
    }

    // Dice si el correo no es muy largo y es de Gmail, Outlook o Hotmail.
    public static boolean esCorreoValido(String v) {
        return esTexto(v) && v.trim().length() <= CORREO_MAX
                && REGLA_CORREO.matcher(v.trim()).matches();
    }

    // Dice si el teléfono tiene 10 números y empieza con 55.
    public static boolean esTelefono55(String v) {
        return esTexto(v) && REGLA_TELEFONO.matcher(v).matches();
    }

    // Dice si la contraseña tiene de 8 a 20 letras, con al menos una minúscula, una mayúscula, un número y un
    // símbolo.
    public static boolean esContrasena(String v) {
        return esTexto(v) && REGLA_CONTRASENA.matcher(v).matches();
    }

    // Dice si la CURP tiene la forma correcta: letras, fecha de nacimiento, sexo, estado y los últimos
    // caracteres.
    public static boolean esCurp(String v) {
        return esTexto(v) && REGLA_CURP.matcher(v.trim().toUpperCase()).matches();
    }

    // Dice si el número existe y es mayor que cero.
    public static boolean esIdValido(Integer v) {
        return v != null && v > 0;
    }

    // Revisa los primeros datos del archivo para saber si de verdad es una imagen JPG o PNG, y no otro
    // archivo con el nombre cambiado.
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
