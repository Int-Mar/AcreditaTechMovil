package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.AvanceResponse;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.List;

/**
 * Avance del trabajador: cuánto lleva y en qué estatus está.
 * Traducción de controladores/avance_controlador.js.
 */
public final class AvanceServicio {

    private AvanceServicio() { }

    /** (antes GET /api/avance) */
    public static Resultado<AvanceResponse> verAvance(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        List<Evaluacion> evaluaciones = DatosPrueba.evaluacionesDe(idUsuario);
        AvanceResponse.Prueba tecnica = resumirPrueba(buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA));
        AvanceResponse.Prueba salud = resumirPrueba(buscarEvaluacion(evaluaciones, Reglas.TIPO_SALUD));

        // Cada prueba aprobada suma 50
        int porcentaje = (tecnica.aprobada ? 50 : 0) + (salud.aprobada ? 50 : 0);

        // Si no está vencida, el estatus depende del porcentaje
        String estatus = usuario.estatus;
        if (!Reglas.ESTATUS_VENCIDA.equals(estatus)) {
            estatus = porcentaje == 100 ? Reglas.ESTATUS_COMPLETADO : Reglas.ESTATUS_EN_PROCESO;
            usuario.estatus = estatus;
        }

        // En salud el trabajador no ve la calificación, solo el estado
        salud.calificacion = null;

        AvanceResponse respuesta = new AvanceResponse();
        respuesta.porcentaje = porcentaje;
        respuesta.estatus = estatus;
        respuesta.tecnica = tecnica;
        respuesta.salud = salud;
        return Resultado.ok(respuesta);
    }

    /** La primera de la lista es la más reciente. */
    static Evaluacion buscarEvaluacion(List<Evaluacion> evaluaciones, int tipo) {
        for (Evaluacion e : evaluaciones) if (e.tipo_evaluacion == tipo) return e;
        return null;
    }

    private static AvanceResponse.Prueba resumirPrueba(Evaluacion evaluacion) {
        AvanceResponse.Prueba prueba = new AvanceResponse.Prueba();
        if (evaluacion == null) {
            prueba.calificacion = 0.0;
            prueba.estado = Reglas.PENDIENTE;
            prueba.aprobada = false;
            prueba.intentos = 0;
            return prueba;
        }
        prueba.calificacion = evaluacion.calificacion;
        prueba.estado = evaluacion.estado_aprobacion;
        prueba.aprobada = Reglas.estaAprobada(evaluacion.estado_aprobacion);
        prueba.intentos = evaluacion.intentos_acumulados;
        return prueba;
    }
}
