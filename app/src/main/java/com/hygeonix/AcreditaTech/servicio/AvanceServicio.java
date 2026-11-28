package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.database.EvaluacionDao;
import com.hygeonix.AcreditaTech.database.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.AvanceResponse;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.List;

/** Avance del trabajador: cuánto lleva y en qué estatus está. */
public final class AvanceServicio {

    private AvanceServicio() { }

    public static Resultado<AvanceResponse> verAvance(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        UsuarioDao usuarios = new UsuarioDao();
        Usuario usuario = usuarios.buscarPorId(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        List<Evaluacion> evaluaciones = new EvaluacionDao().listarDeUsuario(idUsuario);
        AvanceResponse.Prueba tecnica = resumirPrueba(buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA));
        AvanceResponse.Prueba salud = resumirPrueba(buscarEvaluacion(evaluaciones, Reglas.TIPO_SALUD));

        // Cada prueba aprobada suma 50
        int porcentaje = (tecnica.isAprobada() ? 50 : 0) + (salud.isAprobada() ? 50 : 0);

        // Si no está vencida, el estatus depende del porcentaje
        String estatus = usuario.getEstatus();
        if (!Reglas.ESTATUS_VENCIDA.equals(estatus)) {
            String nuevo = porcentaje == 100 ? Reglas.ESTATUS_COMPLETADO : Reglas.ESTATUS_EN_PROCESO;
            if (!nuevo.equals(estatus)) usuarios.actualizarEstatus(idUsuario, nuevo);
            estatus = nuevo;
        }

        // En salud el trabajador no ve la calificación, solo el estado
        salud.setCalificacion(null);

        AvanceResponse respuesta = new AvanceResponse();
        respuesta.setPorcentaje(porcentaje);
        respuesta.setEstatus(estatus);
        respuesta.setTecnica(tecnica);
        respuesta.setSalud(salud);
        return Resultado.ok(respuesta);
    }

    /** La primera de la lista es la más reciente. */
    static Evaluacion buscarEvaluacion(List<Evaluacion> evaluaciones, int tipo) {
        for (Evaluacion e : evaluaciones) if (e.getTipoEvaluacion() == tipo) return e;
        return null;
    }

    private static AvanceResponse.Prueba resumirPrueba(Evaluacion evaluacion) {
        if (evaluacion == null) {
            return new AvanceResponse.Prueba(0.0, Reglas.PENDIENTE, false, 0);
        }
        return new AvanceResponse.Prueba(evaluacion.getCalificacion(), evaluacion.getEstadoAprobacion(),
                Reglas.estaAprobada(evaluacion.getEstadoAprobacion()), evaluacion.getIntentosAcumulados());
    }
}
