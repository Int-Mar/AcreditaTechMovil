package com.hygeonix.AcreditaTech.util;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.dao.EvaluacionDao;
import com.hygeonix.AcreditaTech.dao.GuiaDao;
import com.hygeonix.AcreditaTech.dao.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.Guia;
import com.hygeonix.AcreditaTech.modelo.GuiasResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class GuiaServicio {

    private GuiaServicio() { }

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

    public static Resultado<GuiasResponse> buscarGuias(String token, String texto, boolean soloFavoritas) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario usuario = new UsuarioDao().buscarPorId(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        String busqueda = texto == null ? "" : texto.trim();
        if (busqueda.length() > 50) busqueda = busqueda.substring(0, 50);
        return Resultado.ok(new GuiasResponse(new GuiaDao().buscarPorTitulo(usuario.getIdOficio(), busqueda, soloFavoritas)));
    }

    public static Resultado<Void> cambiarFavorita(String token, int idGuia, boolean favorita) {
        if (AuthServicio.requiereSesion(token) == null) {
            return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);
        }
        GuiaDao guias = new GuiaDao();
        boolean cambio = favorita ? guias.marcarFavorita(idGuia) : guias.quitarFavorita(idGuia);
        if (!cambio) return Resultado.error(Resultado.NO_ENCONTRADO, R.string.error_interno);
        return Resultado.ok(null);
    }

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
