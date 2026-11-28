package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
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
 * Pre-Constancia: ver si la tiene, generarla y renovarla.
 * Traducción de controladores/constancia_controlador.js.
 * El PDF lo dibuja util/ConstanciaPdf con los datos que regresa {@link #descargarPdf}.
 */
public final class ConstanciaServicio {

    private ConstanciaServicio() { }

    // ── Ver mi constancia ──────────────────────────────────────────────────
    // (antes GET /api/constancia)
    public static Resultado<ConstanciaResponse> verMiConstancia(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        ConstanciaResponse respuesta = new ConstanciaResponse();
        PreConstancia constancia = DatosPrueba.constanciaDe(idUsuario);
        if (constancia != null) {
            respuesta.tiene_constancia = true;
            respuesta.puede_generar = false;
            respuesta.codigo = constancia.codigo;
            respuesta.emitida = constancia.fecha_emision;
            respuesta.vigente_hasta = constancia.fecha_vencimiento;
            respuesta.estado = estaVigente(constancia.fecha_vencimiento) ? "Vigente" : "Vencida";
            return Resultado.ok(respuesta);
        }

        respuesta.tiene_constancia = false;
        respuesta.puede_generar = completoLasPruebas(DatosPrueba.evaluacionesDe(idUsuario));
        return Resultado.ok(respuesta);
    }

    // ── Descargar PDF ──────────────────────────────────────────────────────
    // (antes GET /api/constancia/pdf). Si todavía no la tiene, la crea.
    public static synchronized Resultado<DatosConstancia> descargarPdf(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario trabajador = DatosPrueba.buscarUsuario(idUsuario);
        if (trabajador == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        List<Evaluacion> evaluaciones = DatosPrueba.evaluacionesDe(idUsuario);
        if (!completoLasPruebas(evaluaciones)) {
            return Resultado.error(Resultado.PROHIBIDO, R.string.srv_debes_aprobar);
        }

        PreConstancia constancia = DatosPrueba.constanciaDe(idUsuario);

        // Si ya tenía una y venció, no se vuelve a descargar: hay que renovar
        if (constancia != null && !estaVigente(constancia.fecha_vencimiento)) {
            trabajador.estatus = Reglas.ESTATUS_VENCIDA;
            return Resultado.error(Resultado.PROHIBIDO, R.string.srv_constancia_vencida);
        }

        if (constancia == null) {
            Evaluacion tecnica = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA);
            Calendar hoy = Calendar.getInstance();
            Calendar vence = (Calendar) hoy.clone();
            vence.add(Calendar.MONTH, Reglas.MESES_VIGENCIA);

            constancia = new PreConstancia();
            constancia.id_constancia = DatosPrueba.siguienteIdConstancia++;
            constancia.id_evaluacion = tecnica.id_evaluacion;
            constancia.id_usuario = idUsuario;
            constancia.codigo = generarCodigo();
            constancia.fecha_emision = fecha(hoy);
            constancia.fecha_vencimiento = fecha(vence);
            constancia.firma_digital = Cifrado.firmar(
                    constancia.codigo + "|" + idUsuario + "|" + constancia.fecha_emision);
            DatosPrueba.CONSTANCIAS.add(constancia);
        }

        return Resultado.ok(new DatosConstancia(trabajador.copiaSinContrasena(),
                constancia, Reglas.MESES_VIGENCIA));
    }

    // ── Renovar ────────────────────────────────────────────────────────────
    // (antes POST /api/constancia/renovar). Borra la constancia vencida y
    // reinicia las evaluaciones para que las vuelva a presentar.
    public static synchronized Resultado<Void> renovar(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        PreConstancia constancia = DatosPrueba.constanciaDe(idUsuario);
        if (constancia == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_sin_constancia_renovar);
        }
        if (estaVigente(constancia.fecha_vencimiento)) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_constancia_vigente);
        }

        for (int i = DatosPrueba.CONSTANCIAS.size() - 1; i >= 0; i--) {
            if (DatosPrueba.CONSTANCIAS.get(i).id_usuario == idUsuario) DatosPrueba.CONSTANCIAS.remove(i);
        }
        for (Evaluacion e : DatosPrueba.evaluacionesDe(idUsuario)) {
            e.calificacion = 0;
            e.estado_aprobacion = Reglas.PENDIENTE;
            e.intentos_acumulados = 0;
            e.temas_debiles.clear();
        }
        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario != null) usuario.estatus = Reglas.ESTATUS_EN_PROCESO;

        return Resultado.ok(null, R.string.srv_renovada);
    }

    // ── Reglas ─────────────────────────────────────────────────────────────

    /** ¿Aprobó las dos evaluaciones (técnica "Aprobado" y salud "Apto")? */
    static boolean completoLasPruebas(List<Evaluacion> evaluaciones) {
        Evaluacion tecnica = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA);
        Evaluacion salud = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_SALUD);
        return tecnica != null && salud != null
                && Reglas.estaAprobada(tecnica.estado_aprobacion)
                && Reglas.estaAprobada(salud.estado_aprobacion);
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
