package com.hygeonix.AcreditaTech.util;

public final class Reglas {

    public static final int PUNTAJE_MINIMO = 50;
    public static final int MAX_INTENTOS = 5;
    public static final int HORAS_BLOQUEO = 24;
    public static final int MESES_VIGENCIA = 12;

    public static final int TIPO_TECNICA = 1;
    public static final int TIPO_SALUD = 2;

    public static final int ROL_TRABAJADOR = 1;
    public static final int ROL_ADMINISTRADOR = 2;

    public static final String APROBADO = "Aprobado";
    public static final String APTO = "Apto";
    public static final String PENDIENTE = "Pendiente";

    public static final String ESTATUS_EN_PROCESO = "En Diagnóstico";
    public static final String ESTATUS_COMPLETADO = "Preparación Completada";
    public static final String ESTATUS_VENCIDA = "Vencida";

    public static final long DURACION_SESION_MS = 8L * 60 * 60 * 1000;

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Reglas() { }

    // Dice si un estado cuenta como aprobado, ya sea Aprobado o Apto.
    public static boolean estaAprobada(String estado) {
        return APROBADO.equals(estado) || APTO.equals(estado);
    }
}
