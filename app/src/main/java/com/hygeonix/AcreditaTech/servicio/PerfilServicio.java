package com.hygeonix.AcreditaTech.servicio;

import android.content.Context;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.database.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.EditarPerfilRequest;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.util.FotoPerfil;
import com.hygeonix.AcreditaTech.validacion.Validaciones;

import java.io.File;
import java.io.IOException;

/**
 * Perfil del usuario: verlo, editar nombre y teléfono, y cambiar la foto.
 * Los datos se leen y guardan en SQLite con UsuarioDao.
 */
public final class PerfilServicio {

    private PerfilServicio() { }

    // ── Ver perfil ─────────────────────────────────────────────────────────
    public static Resultado<PerfilResponse> verPerfil(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario usuario = new UsuarioDao().buscarPorId(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }
        return Resultado.ok(new PerfilResponse(usuario.copiaSinContrasena()));
    }

    // ── Editar perfil ──────────────────────────────────────────────────────
    // Permite cambiar SOLO nombre y teléfono.
    public static synchronized Resultado<Void> editarPerfil(String token, EditarPerfilRequest datos) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        // Los dos campos deben llegar
        if (datos == null || !Validaciones.esTexto(datos.getNombre()) || !Validaciones.esTexto(datos.getTelefono())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }

        String nombre = datos.getNombre().trim();
        String telefono = datos.getTelefono();

        // Nombre: solo letras y espacios, 5-25 caracteres
        if (!Validaciones.esNombre(nombre)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_nombre_invalido);
        }
        // Teléfono: 10 dígitos empezando con 55
        if (!Validaciones.esTelefono55(telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_telefono_invalido);
        }

        UsuarioDao usuarios = new UsuarioDao();
        if (usuarios.buscarPorId(idUsuario) == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        // El teléfono no lo debe tener otro usuario
        if (usuarios.telefonoUsadoPorOtro(telefono, idUsuario)) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido);
        }

        if (!usuarios.actualizarPerfil(idUsuario, nombre, telefono)) {
            return Resultado.error(Resultado.ERROR_INTERNO, R.string.error_interno);
        }
        return Resultado.ok(null, R.string.srv_perfil_actualizado);
    }

    // ── Subir foto ─────────────────────────────────────────────────────────
    // La foto se guarda como archivo en la memoria interna privada de la app
    // (files/fotos/foto-<id>.jpg) y su ruta en la tabla de usuarios.
    // Regresa la ruta del archivo guardado.
    public static synchronized Resultado<String> subirFoto(Context contexto, String token,
                                                           byte[] foto, String tipo) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        if (foto == null || foto.length == 0) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_sin_imagen);
        }
        // Solo JPG o PNG
        if (!"image/jpeg".equals(tipo) && !"image/png".equals(tipo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_solo_jpg_png);
        }
        // El contenido de verdad debe ser una imagen
        if (!Validaciones.esImagenReal(foto, tipo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_imagen_invalida);
        }
        // Máximo 2 MB
        if (foto.length > Validaciones.FOTO_MAX_BYTES) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_imagen_pesada);
        }

        UsuarioDao usuarios = new UsuarioDao();
        if (usuarios.buscarPorId(idUsuario) == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        // Un nombre por usuario: "foto-5.jpg" (si ya tenía otra, se reemplaza)
        String extension = "image/png".equals(tipo) ? "png" : "jpg";
        File archivo;
        try {
            archivo = FotoPerfil.guardar(contexto, "foto-" + idUsuario + "." + extension, foto);
        } catch (IOException e) {
            return Resultado.error(Resultado.ERROR_INTERNO, R.string.foto_error_guardar);
        }

        if (!usuarios.actualizarFoto(idUsuario, archivo.getAbsolutePath())) {
            return Resultado.error(Resultado.ERROR_INTERNO, R.string.error_interno);
        }
        return Resultado.ok(archivo.getAbsolutePath(), R.string.srv_foto_actualizada);
    }
}
