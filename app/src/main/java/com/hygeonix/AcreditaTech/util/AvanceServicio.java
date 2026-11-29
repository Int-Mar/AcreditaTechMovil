package com.hygeonix.AcreditaTech.util;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.dao.EvaluacionDao;
import com.hygeonix.AcreditaTech.dao.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.AvanceResponse;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.List;

public final class AvanceServicio {

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private AvanceServicio() { }

    // Revisa la sesión y busca al usuario y sus evaluaciones. Con eso calcula su avance: cada prueba aprobada
    // vale la mitad. Si su constancia no está vencida, actualiza su estatus a completado o en proceso según
    // el avance. Oculta la calificación de salud y regresa el resumen.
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

        int porcentaje = (tecnica.isAprobada() ? 50 : 0) + (salud.isAprobada() ? 50 : 0);

        String estatus = usuario.getEstatus();
        if (!Reglas.ESTATUS_VENCIDA.equals(estatus)) {
            String nuevo = porcentaje == 100 ? Reglas.ESTATUS_COMPLETADO : Reglas.ESTATUS_EN_PROCESO;
            if (!nuevo.equals(estatus)) usuarios.actualizarEstatus(idUsuario, nuevo);
            estatus = nuevo;
        }

        salud.setCalificacion(null);

        AvanceResponse respuesta = new AvanceResponse();
        respuesta.setPorcentaje(porcentaje);
        respuesta.setEstatus(estatus);
        respuesta.setTecnica(tecnica);
        respuesta.setSalud(salud);
        return Resultado.ok(respuesta);
    }

    // Busca en la lista la evaluación del tipo que se pide; si no la encuentra, regresa vacío.
    static Evaluacion buscarEvaluacion(List<Evaluacion> evaluaciones, int tipo) {
        for (Evaluacion e : evaluaciones) if (e.getTipoEvaluacion() == tipo) return e;
        return null;
    }

    // Hace un resumen de una prueba: calificación, estado, si está aprobada y cuántos intentos lleva. Si el
    // usuario todavía no la hace, la marca como pendiente con cero.
    private static AvanceResponse.Prueba resumirPrueba(Evaluacion evaluacion) {
        if (evaluacion == null) {
            return new AvanceResponse.Prueba(0.0, Reglas.PENDIENTE, false, 0);
        }
        return new AvanceResponse.Prueba(evaluacion.getCalificacion(), evaluacion.getEstadoAprobacion(),
                Reglas.estaAprobada(evaluacion.getEstadoAprobacion()), evaluacion.getIntentosAcumulados());
    }
}
