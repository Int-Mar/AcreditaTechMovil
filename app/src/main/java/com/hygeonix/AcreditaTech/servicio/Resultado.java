package com.hygeonix.AcreditaTech.servicio;

import androidx.annotation.StringRes;

/**
 * Lo que regresa cada servicio. Es la versión en Java de lo que respondía el
 * servidor: un código (los mismos números que HTTP), un mensaje y los datos.
 *
 * Ejemplo en el backend JS:  res.status(409).json({ mensaje: 'El teléfono ya está registrado' })
 * Aquí:                      Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido)
 *
 * El mensaje es un id de R.string para que salga en el idioma del teléfono.
 */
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

    /** 200, 400, 401... igual que los códigos del servidor. */
    public final int codigo;
    /** Id del texto (R.string.srv_*), o 0 si no hay mensaje. */
    @StringRes
    public final int mensaje;
    /** Lo que se pidió (perfil, guías, avance...). null si hubo error. */
    public final T datos;

    private Resultado(int codigo, @StringRes int mensaje, T datos) {
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public static <T> Resultado<T> ok(T datos) {
        return new Resultado<>(OK, 0, datos);
    }

    public static <T> Resultado<T> ok(T datos, @StringRes int mensaje) {
        return new Resultado<>(OK, mensaje, datos);
    }

    public static <T> Resultado<T> creado(T datos, @StringRes int mensaje) {
        return new Resultado<>(CREADO, mensaje, datos);
    }

    public static <T> Resultado<T> error(int codigo, @StringRes int mensaje) {
        return new Resultado<>(codigo, mensaje, null);
    }

    /** true si salió bien (códigos 200 a 299). */
    public boolean esExito() {
        return codigo >= 200 && codigo < 300;
    }
}
