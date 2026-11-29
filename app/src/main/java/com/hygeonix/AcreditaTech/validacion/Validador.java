package com.hygeonix.AcreditaTech.validacion;

import androidx.annotation.StringRes;

import com.hygeonix.AcreditaTech.R;

import java.util.regex.Pattern;

public final class Validador {

    public static final int CONTRASENA_MIN = 8;
    public static final int CONTRASENA_MAX = 20;
    public static final int CORREO_MAX = Validaciones.CORREO_MAX;
    private static final String[] DOMINIOS = {"gmail.com", "outlook.com", "hotmail.com"};

    private static final Pattern REGLA_USUARIO_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+$");
    private static final Pattern REGLA_DOMINIO =
            Pattern.compile("^[A-Za-z0-9\\-]+(\\.[A-Za-z0-9\\-]+)*\\.[A-Za-z]{2,}$");

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Validador() { }

    // Revisa el nombre que escribió el usuario. Si está vacío, es muy corto o muy largo, o tiene algo que no
    // sean letras, regresa el mensaje de error que toca; si está bien, regresa vacío.
    @StringRes
    public static Integer nombre(String v) {
        String n = v == null ? "" : v.trim();
        if (n.isEmpty()) return R.string.val_nombre_vacio;
        if (n.length() < 5 || n.length() > 25) return R.string.val_nombre_longitud;
        if (!Validaciones.esNombre(n)) return R.string.val_nombre_letras;
        return null;
    }

    // Revisa el teléfono. Si está vacío, tiene algo que no sean números, no empieza con 55 o no tiene 10
    // números, regresa el mensaje de error; si está bien, regresa vacío.
    @StringRes
    public static Integer telefono(String v) {
        String t = v == null ? "" : v.trim();
        if (t.isEmpty()) return R.string.val_telefono_vacio;
        if (!t.matches("\\d+")) return R.string.val_telefono_numeros;
        if (!t.startsWith("55")) return R.string.val_telefono_55;
        if (!Validaciones.esTelefono55(t)) return R.string.val_telefono_10;
        return null;
    }

    // Revisa el correo paso por paso: que no esté vacío, que no tenga espacios, que no sea muy largo, que
    // tenga una sola arroba, que antes y después de la arroba esté bien escrito y que sea de Gmail, Outlook o
    // Hotmail. Regresa el primer error que encuentre, o vacío si todo está bien.
    @StringRes
    public static Integer correo(String v) {
        String c = v == null ? "" : v.trim();
        if (c.isEmpty()) return R.string.val_correo_vacio;
        if (c.contains(" ")) return R.string.val_correo_espacios;
        if (c.length() > CORREO_MAX) return R.string.val_correo_largo;

        int arroba = c.indexOf('@');
        if (arroba < 0) return R.string.val_correo_sin_arroba;
        if (arroba != c.lastIndexOf('@')) return R.string.val_correo_dos_arrobas;

        String usuario = c.substring(0, arroba);
        String dominio = c.substring(arroba + 1);
        if (usuario.isEmpty()) return R.string.val_correo_sin_usuario;
        if (!REGLA_USUARIO_CORREO.matcher(usuario).matches())
            return R.string.val_correo_usuario;
        if (dominio.isEmpty()) return R.string.val_correo_sin_dominio;
        if (!REGLA_DOMINIO.matcher(dominio).matches()) return R.string.val_correo_dominio;
        if (!dominioPermitido(dominio)) return R.string.val_correo_gmail;
        return null;
    }

    // Dice si lo que va después de la arroba es gmail.com, outlook.com o hotmail.com.
    private static boolean dominioPermitido(String dominio) {
        for (String permitido : DOMINIOS) {
            if (permitido.equalsIgnoreCase(dominio)) return true;
        }
        return false;
    }

    // Revisa que la contraseña no esté vacía y que tenga de 8 a 20 letras. Regresa el mensaje de error o
    // vacío si está bien.
    @StringRes
    public static Integer contrasena(String v) {
        if (v == null || v.isEmpty()) return R.string.val_contrasena_vacia;
        if (v.length() < CONTRASENA_MIN)
            return R.string.val_contrasena_corta;
        if (v.length() > CONTRASENA_MAX)
            return R.string.val_contrasena_larga;
        return null;
    }

    // Revisa una contraseña nueva: además del tamaño, que tenga minúscula, mayúscula, número y símbolo.
    // Regresa el mensaje de error o vacío si está bien.
    @StringRes
    public static Integer contrasenaNueva(String v) {
        Integer error = contrasena(v);
        if (error != null) return error;
        if (!Validaciones.esContrasena(v)) return R.string.val_contrasena_regla;
        return null;
    }

    // Revisa que la CURP no esté vacía, que tenga 18 caracteres y la forma correcta. Regresa el mensaje de
    // error o vacío si está bien.
    @StringRes
    public static Integer curp(String v) {
        String c = v == null ? "" : v.trim();
        if (c.isEmpty()) return R.string.val_curp_vacia;
        if (c.length() != 18) return R.string.val_curp_longitud;
        if (!Validaciones.esCurp(c)) return R.string.val_curp_formato;
        return null;
    }
}
