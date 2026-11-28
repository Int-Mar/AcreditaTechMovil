package com.hygeonix.AcreditaTech.servicio;

/** Reglas del negocio de AcreditaTech (reglas.js del backend). */
public final class Reglas {

    /** Se aprueba con MÁS de 50 puntos. */
    public static final int PUNTAJE_MINIMO = 50;
    public static final int MAX_INTENTOS = 5;
    public static final int HORAS_BLOQUEO = 24;
    /** La Pre-Constancia dura 12 meses. */
    public static final int MESES_VIGENCIA = 12;

    public static final int TIPO_TECNICA = 1;
    public static final int TIPO_SALUD = 2;

    public static final int ROL_TRABAJADOR = 1;
    public static final int ROL_ADMINISTRADOR = 2;

    /** Estados de evaluación que cuentan como aprobada. */
    public static final String APROBADO = "Aprobado";
    public static final String APTO = "Apto";
    public static final String PENDIENTE = "Pendiente";

    /** Estatus del usuario. */
    public static final String ESTATUS_EN_PROCESO = "En Diagnóstico";
    public static final String ESTATUS_COMPLETADO = "Preparación Completada";
    public static final String ESTATUS_VENCIDA = "Vencida";

    /** La sesión dura 8 horas (en el backend: expiresIn: '8h' del token JWT). */
    public static final long DURACION_SESION_MS = 8L * 60 * 60 * 1000;

    private Reglas() { }

    public static boolean estaAprobada(String estado) {
        return APROBADO.equals(estado) || APTO.equals(estado);
    }
}
