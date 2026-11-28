package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Catalogo;
import com.hygeonix.AcreditaTech.modelo.LoginRequest;
import com.hygeonix.AcreditaTech.modelo.LoginResponse;
import com.hygeonix.AcreditaTech.modelo.RegistroRequest;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.validacion.Validaciones;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Acceso: iniciar sesión, registro, catálogos y revisar la sesión.
 * Traducción de controladores/acceso_controlador.js y seguridad/sesion.js.
 *
 * En el backend la sesión era un token JWT firmado. Aquí es un texto al azar que
 * se guarda en memoria junto con el id del usuario y la hora en que vence (8 horas).
 */
public final class AuthServicio {

    /** Una sesión abierta: de quién es y cuándo vence. */
    private static class Sesion {
        final int idUsuario;
        final int idTipoUsuario;
        final long vence;

        Sesion(int idUsuario, int idTipoUsuario, long vence) {
            this.idUsuario = idUsuario;
            this.idTipoUsuario = idTipoUsuario;
            this.vence = vence;
        }
    }

    /** Catálogos para el formulario de registro. */
    public static class Catalogos {
        public final List<Catalogo> alcaldias;
        public final List<Catalogo> oficios;

        Catalogos(List<Catalogo> alcaldias, List<Catalogo> oficios) {
            this.alcaldias = alcaldias;
            this.oficios = oficios;
        }
    }

    /** token → sesión. Vive en memoria: al cerrar la app se pierden todas. */
    private static final Map<String, Sesion> SESIONES = new HashMap<>();

    /** Login: máximo 10 intentos cada 15 minutos POR CORREO. */
    private static final LimiteIntentos LIMITE_LOGIN = new LimiteIntentos(15 * 60 * 1000, 10);

    private AuthServicio() { }

    // ── Login ──────────────────────────────────────────────────────────────
    // (antes POST /api/acceso/iniciar-sesion)
    public static synchronized Resultado<LoginResponse> iniciarSesion(LoginRequest datos) {
        // 1. Validar que llegaron los dos campos
        if (datos == null || !Validaciones.esTexto(datos.correo) || !Validaciones.esTexto(datos.contrasena)
                || datos.correo.trim().isEmpty() || datos.contrasena.isEmpty()) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }

        // 2. Normalizar el correo y poner un tope de longitud
        String correo = datos.correo.trim().toLowerCase(Locale.ROOT);

        // 3. Límite de intentos por correo (ya normalizado, así "Juan@" y "juan@" cuentan igual)
        if (!LIMITE_LOGIN.permitir(correo)) {
            return Resultado.error(Resultado.DEMASIADOS_INTENTOS, R.string.srv_demasiados_intentos);
        }

        if (correo.length() > Validaciones.CORREO_MAX || datos.contrasena.length() > 72) {
            return Resultado.error(Resultado.SIN_SESION, R.string.srv_login_incorrecto);
        }

        // 4. Buscar el usuario. Si no existe, responder igual que si la contraseña
        //    fuera mala (nunca decimos cuál de los dos falló, por seguridad)
        Usuario usuario = DatosPrueba.buscarPorCorreo(correo);
        if (usuario == null || !Cifrado.comparar(datos.contrasena, usuario.contrasena)) {
            return Resultado.error(Resultado.SIN_SESION, R.string.srv_login_incorrecto);
        }

        // 5. Crear la sesión (dura 8 horas)
        String token = Cifrado.azarHex(32);
        SESIONES.put(token, new Sesion(usuario.id_usuario, usuario.id_tipo_usuario,
                System.currentTimeMillis() + Reglas.DURACION_SESION_MS));

        LoginResponse respuesta = new LoginResponse();
        respuesta.token = token;
        respuesta.id_tipo_usuario = usuario.id_tipo_usuario;
        return Resultado.ok(respuesta, R.string.srv_sesion_iniciada);
    }

    // ── Sesión ─────────────────────────────────────────────────────────────
    // (antes el middleware requiereSesion)

    /** Regresa el id del usuario de la sesión, o null si no hay sesión o ya venció. */
    public static synchronized Integer requiereSesion(String token) {
        if (token == null) return null;
        Sesion sesion = SESIONES.get(token);
        if (sesion == null) return null;
        if (System.currentTimeMillis() > sesion.vence) {
            SESIONES.remove(token);
            return null;
        }
        return sesion.idUsuario;
    }

    /** ¿La sesión es de un administrador? (antes soloAdministrador). */
    public static synchronized boolean esAdministrador(String token) {
        if (requiereSesion(token) == null) return false;
        return SESIONES.get(token).idTipoUsuario == Reglas.ROL_ADMINISTRADOR;
    }

    public static boolean sesionActiva(String token) {
        return requiereSesion(token) != null;
    }

    public static synchronized void cerrarSesion(String token) {
        if (token != null) SESIONES.remove(token);
    }

    // ── Catálogos ──────────────────────────────────────────────────────────
    // (antes GET /api/acceso/catalogos)
    public static Resultado<Catalogos> obtenerCatalogos() {
        return Resultado.ok(new Catalogos(DatosPrueba.ALCALDIAS, DatosPrueba.OFICIOS));
    }

    // ── Registro ───────────────────────────────────────────────────────────
    // (antes POST /api/acceso/registro). El registro se hace en la web.
    public static synchronized Resultado<Integer> registrar(RegistroRequest datos) {
        // 1. Los campos de texto deben llegar
        if (datos == null || !Validaciones.esTexto(datos.nombre) || !Validaciones.esTexto(datos.correo)
                || !Validaciones.esTexto(datos.contrasena) || !Validaciones.esTexto(datos.telefono)
                || !Validaciones.esTexto(datos.curp)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }
        if (!Validaciones.esIdValido(datos.id_alcaldia) || !Validaciones.esIdValido(datos.id_oficio)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }
        if (!datos.acepta_terminos) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_acepta_terminos);
        }

        // 2. Limpiar y normalizar ANTES de validar y de buscar duplicados
        String nombre = datos.nombre.trim();
        String correo = datos.correo.trim().toLowerCase(Locale.ROOT);
        String curp = datos.curp.trim().toUpperCase(Locale.ROOT);

        // 3. Validar el formato (las reglas viven en validacion/Validaciones)
        if (!Validaciones.esNombre(nombre)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_nombre_invalido);
        }
        if (!Validaciones.esTelefono55(datos.telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_telefono_invalido);
        }
        if (!Validaciones.esCorreoValido(correo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_correo_invalido);
        }
        if (!Validaciones.esContrasena(datos.contrasena)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_contrasena_invalida);
        }
        if (!Validaciones.esCurp(curp)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_curp_invalida);
        }

        // 4. La alcaldía y el oficio deben existir
        String alcaldia = DatosPrueba.nombreDe(DatosPrueba.ALCALDIAS, datos.id_alcaldia);
        String oficio = DatosPrueba.nombreDe(DatosPrueba.OFICIOS, datos.id_oficio);
        if (alcaldia == null || oficio == null) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_alcaldia_oficio);
        }

        // 5. Revisar duplicados
        if (DatosPrueba.buscarPorCorreo(correo) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_correo_repetido);
        }
        if (DatosPrueba.buscarPorTelefono(datos.telefono) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido);
        }
        if (DatosPrueba.buscarPorCurp(curp) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_curp_repetida);
        }

        // 6. Cifrar la contraseña y guardar (en memoria)
        Usuario nuevo = new Usuario();
        nuevo.id_usuario = DatosPrueba.siguienteIdUsuario++;
        nuevo.id_tipo_usuario = Reglas.ROL_TRABAJADOR;
        nuevo.nombre = nombre;
        nuevo.correo = correo;
        nuevo.contrasena = Cifrado.cifrar(datos.contrasena);
        nuevo.telefono = datos.telefono;
        nuevo.curp = curp;
        nuevo.id_alcaldia = datos.id_alcaldia;
        nuevo.nombre_alcaldia = alcaldia;
        nuevo.id_oficio = datos.id_oficio;
        nuevo.nombre_oficio = oficio;
        nuevo.estatus = Reglas.ESTATUS_EN_PROCESO;
        nuevo.fecha_registro = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        DatosPrueba.USUARIOS.add(nuevo);

        return Resultado.creado(nuevo.id_usuario, R.string.srv_registro_exitoso);
    }
}
