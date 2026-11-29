package com.hygeonix.AcreditaTech.util;

import android.content.Context;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.dao.UsuarioDao;
import com.hygeonix.AcreditaTech.modelo.EditarPerfilRequest;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.validacion.Validaciones;

import java.io.File;
import java.io.IOException;

public final class PerfilServicio {

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private PerfilServicio() { }

    // Revisa la sesión, busca al usuario y regresa sus datos sin la contraseña.
    public static Resultado<PerfilResponse> verPerfil(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario usuario = new UsuarioDao().buscarPorId(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }
        return Resultado.ok(new PerfilResponse(usuario.copiaSinContrasena()));
    }

    // Cambia el nombre y el teléfono del usuario. Revisa la sesión, que los datos vengan llenos y bien
    // escritos, que el usuario exista y que el teléfono no lo use otra persona. Si todo está bien, guarda los
    // cambios.
    public static synchronized Resultado<Void> editarPerfil(String token, EditarPerfilRequest datos) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        if (datos == null || !Validaciones.esTexto(datos.getNombre()) || !Validaciones.esTexto(datos.getTelefono())) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }

        String nombre = datos.getNombre().trim();
        String telefono = datos.getTelefono();

        if (!Validaciones.esNombre(nombre)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_nombre_invalido);
        }
        if (!Validaciones.esTelefono55(telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_telefono_invalido);
        }

        UsuarioDao usuarios = new UsuarioDao();
        if (usuarios.buscarPorId(idUsuario) == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        if (usuarios.telefonoUsadoPorOtro(telefono, idUsuario)) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido);
        }

        if (!usuarios.actualizarPerfil(idUsuario, nombre, telefono)) {
            return Resultado.error(Resultado.ERROR_INTERNO, R.string.error_interno);
        }
        return Resultado.ok(null, R.string.srv_perfil_actualizado);
    }

    // Guarda la foto de perfil. Revisa la sesión, que sí venga una foto, que sea JPG o PNG de verdad y que no
    // pese demasiado. Luego la guarda en el teléfono con el número del usuario en el nombre y anota dónde
    // quedó.
    public static synchronized Resultado<String> subirFoto(Context contexto, String token,
                                                           byte[] foto, String tipo) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        if (foto == null || foto.length == 0) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_sin_imagen);
        }
        if (!"image/jpeg".equals(tipo) && !"image/png".equals(tipo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_solo_jpg_png);
        }
        if (!Validaciones.esImagenReal(foto, tipo)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_imagen_invalida);
        }
        if (foto.length > Validaciones.FOTO_MAX_BYTES) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_imagen_pesada);
        }

        UsuarioDao usuarios = new UsuarioDao();
        if (usuarios.buscarPorId(idUsuario) == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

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
