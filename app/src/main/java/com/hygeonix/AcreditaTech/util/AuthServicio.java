package com.hygeonix.AcreditaTech.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.dao.CatalogoDao;
import com.hygeonix.AcreditaTech.dao.UsuarioDao;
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

public final class AuthServicio {

    private static class Sesion {
        final int idUsuario;
        final int idTipoUsuario;
        final long vence;

        // Crea una sesión guardando quién es el usuario, qué tipo de usuario es y hasta cuándo dura.
        Sesion(int idUsuario, int idTipoUsuario, long vence) {
            this.idUsuario = idUsuario;
            this.idTipoUsuario = idTipoUsuario;
            this.vence = vence;
        }
    }

    public static class Catalogos {
        public final List<Catalogo> alcaldias;
        public final List<Catalogo> oficios;

        // Junta en un solo paquete la lista de alcaldías y la lista de oficios.
        Catalogos(List<Catalogo> alcaldias, List<Catalogo> oficios) {
            this.alcaldias = alcaldias;
            this.oficios = oficios;
        }
    }

    private static final Map<String, Sesion> SESIONES = new HashMap<>();
    private static final String ARCHIVO_SESIONES = "acredita_sesiones";
    private static SharedPreferences sesionesGuardadas;

    private static final LimiteIntentos LIMITE_LOGIN = new LimiteIntentos(15 * 60 * 1000, 10);

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private AuthServicio() { }

    // Al abrir la app, lee las sesiones que se guardaron en el teléfono y las vuelve a cargar en memoria. Si
    // alguna está dañada, la borra.
    public static synchronized void iniciar(Context contexto) {
        sesionesGuardadas = contexto.getApplicationContext()
                .getSharedPreferences(ARCHIVO_SESIONES, Context.MODE_PRIVATE);
        SESIONES.clear();
        for (Map.Entry<String, ?> guardada : sesionesGuardadas.getAll().entrySet()) {
            String[] partes = String.valueOf(guardada.getValue()).split("\\|");
            if (partes.length != 3) continue;
            try {
                SESIONES.put(guardada.getKey(), new Sesion(Integer.parseInt(partes[0]),
                        Integer.parseInt(partes[1]), Long.parseLong(partes[2])));
            } catch (NumberFormatException e) {
                sesionesGuardadas.edit().remove(guardada.getKey()).apply();
            }
        }
    }

    // Guarda una sesión nueva en memoria y también en el teléfono, para que siga activa aunque se cierre la
    // app.
    private static void guardarSesion(String token, Sesion sesion) {
        SESIONES.put(token, sesion);
        if (sesionesGuardadas != null) {
            sesionesGuardadas.edit()
                    .putString(token, sesion.idUsuario + "|" + sesion.idTipoUsuario + "|" + sesion.vence)
                    .apply();
        }
    }

    // Quita una sesión de la memoria y del teléfono.
    private static void borrarSesion(String token) {
        SESIONES.remove(token);
        if (sesionesGuardadas != null) sesionesGuardadas.edit().remove(token).apply();
    }

    // Revisa que el correo y la contraseña vengan escritos y que no se haya intentado entrar demasiadas
    // veces. Luego busca al usuario por su correo y compara la contraseña. Si todo está bien, crea una llave
    // de sesión al azar, la guarda y la regresa; si no, regresa un mensaje de error.
    public static synchronized Resultado<LoginResponse> iniciarSesion(LoginRequest datos) {
        if (datos == null || !Validaciones.esTexto(datos.getCorreo()) || !Validaciones.esTexto(datos.getContrasena())
                || datos.getCorreo().trim().isEmpty() || datos.getContrasena().isEmpty()) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }

        String correo = datos.getCorreo().trim().toLowerCase(Locale.ROOT);

        if (!LIMITE_LOGIN.permitir(correo)) {
            return Resultado.error(Resultado.DEMASIADOS_INTENTOS, R.string.srv_demasiados_intentos);
        }

        if (correo.length() > Validaciones.CORREO_MAX || datos.getContrasena().length() > 72) {
            return Resultado.error(Resultado.SIN_SESION, R.string.srv_login_incorrecto);
        }

        Usuario usuario = new UsuarioDao().buscarPorCorreo(correo);
        if (usuario == null || !Cifrado.comparar(datos.getContrasena(), usuario.getContrasena())) {
            return Resultado.error(Resultado.SIN_SESION, R.string.srv_login_incorrecto);
        }

        String token = Cifrado.azarHex(32);
        guardarSesion(token, new Sesion(usuario.getIdUsuario(), usuario.getIdTipoUsuario(),
                System.currentTimeMillis() + Reglas.DURACION_SESION_MS));

        LoginResponse respuesta = new LoginResponse(token, usuario.getIdTipoUsuario());
        return Resultado.ok(respuesta, R.string.srv_sesion_iniciada);
    }

    // Revisa si la llave de sesión existe y todavía no se vence. Si está bien, regresa el número del usuario;
    // si se venció la borra, y si no existe regresa vacío.
    public static synchronized Integer requiereSesion(String token) {
        if (token == null) return null;
        Sesion sesion = SESIONES.get(token);
        if (sesion == null) return null;
        if (System.currentTimeMillis() > sesion.vence) {
            borrarSesion(token);
            return null;
        }
        return sesion.idUsuario;
    }

    // Dice si la persona con esta sesión es administrador.
    public static synchronized boolean esAdministrador(String token) {
        if (requiereSesion(token) == null) return false;
        return SESIONES.get(token).idTipoUsuario == Reglas.ROL_ADMINISTRADOR;
    }

    // Dice si la sesión sigue activa.
    public static boolean sesionActiva(String token) {
        return requiereSesion(token) != null;
    }

    // Cierra la sesión borrándola de la memoria y del teléfono.
    public static synchronized void cerrarSesion(String token) {
        if (token != null) borrarSesion(token);
    }

    // Trae de la base de datos la lista de alcaldías y la de oficios para llenar las opciones del registro.
    public static Resultado<Catalogos> obtenerCatalogos() {
        CatalogoDao catalogos = new CatalogoDao();
        return Resultado.ok(new Catalogos(catalogos.listarAlcaldias(), catalogos.listarOficios()));
    }

    // Registra a un usuario nuevo. Primero revisa que todos los datos vengan llenos, que haya aceptado los
    // términos y que el nombre, teléfono, correo, contraseña y CURP estén bien escritos. Luego revisa que la
    // alcaldía y el oficio existan y que el correo, el teléfono y la CURP no estén usados por alguien más. Si
    // todo está bien, guarda al usuario con su contraseña protegida y la fecha de hoy, y regresa su número
    // nuevo.
    public static synchronized Resultado<Integer> registrar(RegistroRequest datos) {
        if (datos == null || !Validaciones.esTexto(datos.getNombre()) || !Validaciones.esTexto(datos.getCorreo())
                || !Validaciones.esTexto(datos.getContrasena()) || !Validaciones.esTexto(datos.getTelefono())
                || !Validaciones.esTexto(datos.getCurp())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }
        if (!Validaciones.esIdValido(datos.getIdAlcaldia()) || !Validaciones.esIdValido(datos.getIdOficio())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }
        if (!datos.isAceptaTerminos()) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_acepta_terminos);
        }

        String nombre = datos.getNombre().trim();
        String correo = datos.getCorreo().trim().toLowerCase(Locale.ROOT);
        String telefono = datos.getTelefono();
        String curp = datos.getCurp().trim().toUpperCase(Locale.ROOT);

        if (!Validaciones.esNombre(nombre)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_nombre_invalido);
        }
        if (!Validaciones.esTelefono55(telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_telefono_invalido);
        }
        if (!Validaciones.esCorreoValido(correo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_correo_invalido);
        }
        if (!Validaciones.esContrasena(datos.getContrasena())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_contrasena_invalida);
        }
        if (!Validaciones.esCurp(curp)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_curp_invalida);
        }

        CatalogoDao catalogos = new CatalogoDao();
        if (!catalogos.existeAlcaldia(datos.getIdAlcaldia()) || !catalogos.existeOficio(datos.getIdOficio())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_alcaldia_oficio);
        }

        UsuarioDao usuarios = new UsuarioDao();
        if (usuarios.buscarPorCorreo(correo) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_correo_repetido);
        }
        if (usuarios.buscarPorTelefono(telefono) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido);
        }
        if (usuarios.buscarPorCurp(curp) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_curp_repetida);
        }

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
        Usuario nuevo = new Usuario(Reglas.ROL_TRABAJADOR, nombre, correo, Cifrado.cifrar(datos.getContrasena()),
                telefono, curp, datos.getIdAlcaldia(), datos.getIdOficio(), Reglas.ESTATUS_EN_PROCESO, hoy);
        long idNuevo = usuarios.insertar(nuevo);
        if (idNuevo < 0) {
            return Resultado.error(Resultado.ERROR_INTERNO, R.string.error_interno);
        }

        return Resultado.creado((int) idNuevo, R.string.srv_registro_exitoso);
    }
}
