package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.database.EvaluacionDao;
import com.hygeonix.AcreditaTech.database.GuiaDao;
import com.hygeonix.AcreditaTech.database.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Guías de estudio del oficio del usuario (se leen de SQLite con GuiaDao). */
public final class GuiaServicio {

    private GuiaServicio() { }

    /**
     * @param tipo     1 = técnica, 2 = salud, null = todas.
     * @param refuerzo true = solo guías de los temas donde le fue mal en su último intento.
     */
    public static Resultado<GuiasResponse> verGuias(String token, Integer tipo, boolean refuerzo) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        if (tipo != null && tipo != Reglas.TIPO_TECNICA && tipo != Reglas.TIPO_SALUD) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_tipo_guia);
        }

        Usuario usuario = new UsuarioDao().buscarPorId(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        List<Guia> guias = new GuiaDao().listarPorOficio(usuario.getIdOficio(), tipo);
        if (refuerzo) guias = soloTemasDebiles(guias, idUsuario);
        return Resultado.ok(new GuiasResponse(guias));
    }

    /** Deja solo las guías cuyo tema salió débil en su último intento. */
    private static List<Guia> soloTemasDebiles(List<Guia> guias, int idUsuario) {
        Set<String> temasDebiles = new HashSet<>();
        for (Evaluacion e : new EvaluacionDao().listarDeUsuario(idUsuario)) {
            if (!Reglas.PENDIENTE.equals(e.getEstadoAprobacion())) temasDebiles.addAll(e.getTemasDebiles());
        }
        List<Guia> refuerzo = new ArrayList<>();
        for (Guia g : guias) {
            if (temasDebiles.contains(g.getCodigoTema())) refuerzo.add(g);
        }
        return refuerzo;
    }
}
