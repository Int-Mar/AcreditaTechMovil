package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Guías de estudio del oficio del usuario.
 * Traducción de controladores/guias_controlador.js y modelos/guias_modelo.js.
 */
public final class GuiaServicio {

    private GuiaServicio() { }

    /**
     * (antes GET /api/guias?tipo=1|2&refuerzo=1)
     *
     * @param tipo     1 = técnica, 2 = salud, null = todas.
     * @param refuerzo true = solo guías de los temas donde le fue mal en su último intento.
     */
    public static Resultado<GuiasResponse> verGuias(String token, Integer tipo, boolean refuerzo) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        if (tipo != null && tipo != Reglas.TIPO_TECNICA && tipo != Reglas.TIPO_SALUD) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_tipo_guia);
        }

        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        GuiasResponse respuesta = new GuiasResponse();
        respuesta.guias = refuerzo
                ? listarGuiasDeRefuerzo(idUsuario, usuario.id_oficio, tipo)
                : listarGuias(usuario.id_oficio, tipo);
        return Resultado.ok(respuesta);
    }

    /** Guías del oficio, ordenadas por tipo y por id (ORDER BY id_tipo_evaluacion, id_tutorial). */
    private static List<Guia> listarGuias(int idOficio, Integer tipo) {
        List<Guia> lista = new ArrayList<>();
        for (int t = Reglas.TIPO_TECNICA; t <= Reglas.TIPO_SALUD; t++) {
            for (Guia g : DatosPrueba.GUIAS) {
                if (g.id_oficio == idOficio && g.id_tipo_evaluacion == t
                        && (tipo == null || g.id_tipo_evaluacion == tipo)) {
                    lista.add(g);
                }
            }
        }
        return lista;
    }

    /** Solo las guías cuyo tema salió débil (la mitad de los puntos o menos) en su último intento. */
    private static List<Guia> listarGuiasDeRefuerzo(int idUsuario, int idOficio, Integer tipo) {
        Set<String> temasDebiles = new HashSet<>();
        for (Evaluacion e : DatosPrueba.evaluacionesDe(idUsuario)) {
            if (!Reglas.PENDIENTE.equals(e.estado_aprobacion)) temasDebiles.addAll(e.temas_debiles);
        }
        List<Guia> lista = new ArrayList<>();
        for (Guia g : listarGuias(idOficio, tipo)) {
            if (temasDebiles.contains(g.codigo_tema)) lista.add(g);
        }
        return lista;
    }
}
