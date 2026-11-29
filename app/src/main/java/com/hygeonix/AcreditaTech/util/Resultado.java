package com.hygeonix.AcreditaTech.util;

import androidx.annotation.StringRes;

public class Resultado<T> {

    public static final int OK = 200;
    public static final int CREADO = 201;
    public static final int DATOS_INVALIDOS = 400;
    public static final int SIN_SESION = 401;
    public static final int PROHIBIDO = 403;
    public static final int NO_ENCONTRADO = 404;
    public static final int CONFLICTO = 409;
    public static final int DEMASIADOS_INTENTOS = 429;
    public static final int ERROR_INTERNO = 500;

    public final int codigo;
    @StringRes
    public final int mensaje;
    public final T datos;

    // Crea un resultado con su código, su mensaje y sus datos. Es privado para que solo se creen con los
    // métodos de abajo.
    private Resultado(int codigo, @StringRes int mensaje, T datos) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    // Crea un resultado de éxito con los datos que se le dan y sin mensaje.
    public static <T> Resultado<T> ok(T datos) {
        return new Resultado<>(OK, 0, datos);
    }

    // Crea un resultado de éxito con los datos y un mensaje para mostrar.
    public static <T> Resultado<T> ok(T datos, @StringRes int mensaje) {
        return new Resultado<>(OK, mensaje, datos);
    }

    // Crea un resultado que avisa que algo nuevo se guardó bien, con sus datos y un mensaje.
    public static <T> Resultado<T> creado(T datos, @StringRes int mensaje) {
        return new Resultado<>(CREADO, mensaje, datos);
    }

    // Crea un resultado de error con su código y el mensaje que explica qué pasó.
    public static <T> Resultado<T> error(int codigo, @StringRes int mensaje) {
        return new Resultado<>(codigo, mensaje, null);
    }

    // Dice si el resultado salió bien.
    public boolean esExito() {
        return codigo >= 200 && codigo < 300;
    }
}
