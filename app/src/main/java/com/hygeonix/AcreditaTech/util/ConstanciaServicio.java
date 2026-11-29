package com.hygeonix.AcreditaTech.util;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.dao.ConstanciaDao;
import com.hygeonix.AcreditaTech.dao.EvaluacionDao;
import com.hygeonix.AcreditaTech.dao.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.ConstanciaResponse;
import com.hygeonix.AcreditaTech.modelo.DatosConstancia;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;
import com.hygeonix.AcreditaTech.modelo.PreConstancia;
import com.hygeonix.AcreditaTech.modelo.Usuario;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public final class ConstanciaServicio {

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private ConstanciaServicio() { }

    // Revisa la sesión y busca si el usuario ya tiene constancia. Si la tiene, regresa su código, fechas y si
    // sigue vigente o ya venció. Si no la tiene, dice si ya puede generarla porque aprobó las dos pruebas.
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

    // Prepara los datos para el PDF de la constancia. Revisa la sesión, que el usuario exista y que haya
    // aprobado las dos pruebas. Si su constancia ya venció, lo avisa y cambia su estatus. Si todavía no tiene
    // constancia, crea una nueva con un código al azar, la fecha de hoy, la fecha en que vence y su firma, y
    // la guarda. Al final regresa los datos del trabajador, sin su contraseña, junto con la constancia.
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

    // Deja al usuario empezar de nuevo cuando su constancia ya venció. Revisa la sesión y que sí tenga una
    // constancia vencida. Luego la borra, reinicia sus evaluaciones y lo regresa a en proceso.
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

    // Dice si el usuario aprobó las dos pruebas: la técnica y la de salud.
    static boolean completoLasPruebas(List<Evaluacion> evaluaciones) {
        Evaluacion tecnica = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_TECNICA);
        Evaluacion salud = AvanceServicio.buscarEvaluacion(evaluaciones, Reglas.TIPO_SALUD);
        return tecnica != null && salud != null
                && Reglas.estaAprobada(tecnica.getEstadoAprobacion())
                && Reglas.estaAprobada(salud.getEstadoAprobacion());
    }

    // Dice si la fecha de vencimiento todavía no ha pasado comparándola con la fecha de hoy.
    static boolean estaVigente(String fechaVencimiento) {
        return fechaVencimiento != null && fechaVencimiento.compareTo(fecha(Calendar.getInstance())) >= 0;
    }

    // Crea un código para la constancia que empieza con ACR y sigue con letras y números al azar.
    private static String generarCodigo() {
        return "ACR-" + Cifrado.azarHex(4).toUpperCase(Locale.ROOT);
    }

    // Convierte una fecha del calendario en texto con el formato año-mes-día.
    private static String fecha(Calendar calendario) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(calendario.getTime());
    }
}
