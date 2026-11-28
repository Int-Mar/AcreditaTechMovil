package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.database.ConstanciaDao;
import com.hygeonix.AcreditaTech.database.EvaluacionDao;
import com.hygeonix.AcreditaTech.database.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.ConstanciaResponse;
import com.hygeonix.AcreditaTech.modelo.DatosConstancia;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.PreConstancia;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * Pre-Constancia: ver si la tiene, generarla y renovarla. Se guarda en SQLite
 * con ConstanciaDao. El PDF lo dibuja util/ConstanciaPdf con los datos que
 * regresa {@link #descargarPdf}.
 */
public final class ConstanciaServicio {

    private ConstanciaServicio() { }

    // ── Ver mi constancia ──────────────────────────────────────────────────
    public static Resultado<ConstanciaResponse> verMiConstancia(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        ConstanciaResponse respuesta = new ConstanciaResponse();
        PreConstancia constancia = new ConstanciaDao().buscarDeUsuario(idUsuario);
        if (constancia != null) {
            respuesta.setTieneConstancia(true);
            respuesta.setPuedeGenerar(false);
            respuesta.setCodigo(constancia.getCodigo());
            respuesta.setEmitida(constancia.getFechaEmision());
            respuesta.setVigenteHasta(constancia.getFechaVencimiento());
            respuesta.setEstado(estaVigente(constancia.getFechaVencimiento()) ? "Vigente" : "Vencida");
            return Resultado.ok(respuesta);
        }

        respuesta.setTieneConstancia(false);
        respuesta.setPuedeGenerar(completoLasPruebas(new EvaluacionDao().listarDeUsuario(idUsuario)));
        return Resultado.ok(respuesta);
    }

    // ── Descargar PDF ──────────────────────────────────────────────────────
    // Si todavía no la tiene, la crea y la guarda.
    public static synchronized Resultado<DatosConstancia> descargarPdf(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        UsuarioDao usuarios = new UsuarioDao();
        Usuario trabajador = usuarios.buscarPorId(idUsuario);
        if (trabajador == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        List<Evaluacion> evaluaciones = new EvaluacionDao().listarDeUsuario(idUsuario);
        if (!completoLasPruebas(evaluaciones)) {
            return Resultado.error(Resultado.PROHIBIDO, R.string.srv_debes_aprobar);
        }

        ConstanciaDao constancias = new ConstanciaDao();
        PreConstancia constancia = constancias.buscarDeUsuario(idUsuario);

        // Si ya tenía una y venció, no se vuelve a descargar: hay que renovar
        if (constancia != null && !estaVigente(constancia.getFechaVencimiento())) {
            usuarios.actualizarEstatus(idUsuario, Reglas.ESTATUS_VENCIDA);
            return Resultado.error(Resultado.PROHIBIDO, R.string.srv_constancia_vencida);
        }

        if (constancia == null) {
            Evaluacion tecnica = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA);
            Calendar hoy = Calendar.getInstance();
            Calendar vence = (Calendar) hoy.clone();
            vence.add(Calendar.MONTH, Reglas.MESES_VIGENCIA);

            String codigo = generarCodigo();
            String emision = fecha(hoy);
            constancia = new PreConstancia(tecnica.getIdEvaluacion(), idUsuario, codigo, emision,
                    fecha(vence), Cifrado.firmar(codigo + "|" + idUsuario + "|" + emision));
            long idNueva = constancias.insertar(constancia);
            if (idNueva < 0) {
                return Resultado.error(Resultado.ERROR_INTERNO, R.string.error_interno);
            }
            constancia.setIdConstancia((int) idNueva);
        }

        return Resultado.ok(new DatosConstancia(trabajador.copiaSinContrasena(),
                constancia, Reglas.MESES_VIGENCIA));
    }

    // ── Renovar ────────────────────────────────────────────────────────────
    // Borra la constancia vencida y reinicia las evaluaciones para que las
    // vuelva a presentar.
    public static synchronized Resultado<Void> renovar(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        ConstanciaDao constancias = new ConstanciaDao();
        PreConstancia constancia = constancias.buscarDeUsuario(idUsuario);
        if (constancia == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_sin_constancia_renovar);
        }
        if (estaVigente(constancia.getFechaVencimiento())) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_constancia_vigente);
        }

        constancias.borrarDeUsuario(idUsuario);
        new EvaluacionDao().reiniciarDeUsuario(idUsuario, Reglas.PENDIENTE);
        new UsuarioDao().actualizarEstatus(idUsuario, Reglas.ESTATUS_EN_PROCESO);

        return Resultado.ok(null, R.string.srv_renovada);
    }

    // ── Reglas ─────────────────────────────────────────────────────────────

    /** ¿Aprobó las dos evaluaciones (técnica "Aprobado" y salud "Apto")? */
    static boolean completoLasPruebas(List<Evaluacion> evaluaciones) {
        Evaluacion tecnica = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA);
        Evaluacion salud = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_SALUD);
        return tecnica != null && salud != null
                && Reglas.estaAprobada(tecnica.getEstadoAprobacion())
                && Reglas.estaAprobada(salud.getEstadoAprobacion());
    }

    /** Vigente si vence hoy o después. Las fechas "aaaa-mm-dd" se pueden comparar como texto. */
    static boolean estaVigente(String fechaVencimiento) {
        return fechaVencimiento != null && fechaVencimiento.compareTo(fecha(Calendar.getInstance())) >= 0;
    }

    /** Folio: "ACR-" + 8 caracteres hexadecimales al azar. */
    private static String generarCodigo() {
        return "ACR-" + Cifrado.azarHex(4).toUpperCase(Locale.ROOT);
    }

    private static String fecha(Calendar calendario) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(calendario.getTime());
    }
}
