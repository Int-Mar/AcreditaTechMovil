package com.hygeonix.AcreditaTech.servicio;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.EditarPerfilRequest;
import com.hygeonix.AcreditaTech.modelo.PerfilResponse;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.validacion.Validaciones;

/**
 * Perfil del usuario: verlo, editar nombre y teléfono, y cambiar la foto.
 * Traducción de controladores/perfil_controlador.js.
 */
public final class PerfilServicio {

    private PerfilServicio() { }

    // ── Ver perfil ─────────────────────────────────────────────────────────
    // (antes GET /api/perfil)
    public static Resultado<PerfilResponse> verPerfil(String token) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        PerfilResponse respuesta = new PerfilResponse();
        respuesta.perfil = usuario.copiaSinContrasena();
        return Resultado.ok(respuesta);
    }

    // ── Editar perfil ──────────────────────────────────────────────────────
    // (antes PUT /api/perfil). Permite cambiar SOLO nombre y teléfono.
    public static synchronized Resultado<Void> editarPerfil(String token, EditarPerfilRequest datos) {
        Integer idUsuario = AuthServicio.requiereSesion(token);
        if (idUsuario == null) return Resultado.error(Resultado.SIN_SESION, R.string.srv_inicia_sesion);

        // Los dos campos deben llegar
        if (datos == null || !Validaciones.esTexto(datos.nombre) || !Validaciones.esTexto(datos.telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_faltan_datos);
        }

        String nombre = datos.nombre.trim();

        // Nombre: solo letras y espacios, 5-25 caracteres
        if (!Validaciones.esNombre(nombre)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_nombre_invalido);
        }
        // Teléfono: 10 dígitos empezando con 55
        if (!Validaciones.esTelefono55(datos.telefono)) {
            return Resultado.error(Resultado.DATOS_INVALIDOS, R.string.srv_telefono_invalido);
        }

        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        // El teléfono no lo debe tener otro usuario
        if (DatosPrueba.buscarTelefonoDeOtro(datos.telefono, idUsuario) != null) {
            return Resultado.error(Resultado.CONFLICTO, R.string.srv_telefono_repetido);
        }

        usuario.nombre = nombre;
        usuario.telefono = datos.telefono;
        return Resultado.ok(null, R.string.srv_perfil_actualizado);
    }

    // ── Subir foto ─────────────────────────────────────────────────────────
    // (antes POST /api/perfil/foto). En el backend la foto se subía a Supabase
    // Storage; aquí se queda en memoria dentro del usuario.
    public static synchronized Resultado<String> subirFoto(String token, byte[] foto, String tipo) {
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

        Usuario usuario = DatosPrueba.buscarUsuario(idUsuario);
        if (usuario == null) {
            return Resultado.error(Resultado.NO_ENCONTRADO, R.string.srv_usuario_no_encontrado);
        }

        // Nombre único para la foto: "foto-5.jpg", "foto-5.png" (si había otra, se reemplaza)
        String extension = "image/png".equals(tipo) ? "png" : "jpg";
        usuario.foto_url = "foto-" + idUsuario + "." + extension;
        usuario.foto = foto;
        return Resultado.ok(usuario.foto_url, R.string.srv_foto_actualizada);
    }
}
