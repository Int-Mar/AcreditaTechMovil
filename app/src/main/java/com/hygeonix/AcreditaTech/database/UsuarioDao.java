package com.hygeonix.AcreditaTech.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaAlcaldias;
import com.hygeonix.AcreditaTech.database.ContratoBD.TablaOficios;
import com.hygeonix.AcreditaTech.database.ContratoBD.TablaUsuarios;
import com.hygeonix.AcreditaTech.modelo.Usuario;

/** Todo el SQL de la tabla de usuarios (musuario). */
public class UsuarioDao {

    /**
     * SELECT con el nombre de la alcaldía y del oficio (JOIN con los catálogos).
     * Se le agrega el WHERE en cada búsqueda; los valores siempre van con "?".
     */
    private static final String SELECT_USUARIO = "SELECT u." + TablaUsuarios.ID
            + ", u." + TablaUsuarios.ID_TIPO_USUARIO
            + ", u." + TablaUsuarios.NOMBRE
            + ", u." + TablaUsuarios.CORREO
            + ", u." + TablaUsuarios.CONTRASENA
            + ", u." + TablaUsuarios.TELEFONO
            + ", u." + TablaUsuarios.CURP
            + ", u." + TablaUsuarios.RUTA_FOTO
            + ", u." + TablaUsuarios.ESTATUS
            + ", u." + TablaUsuarios.FECHA_REGISTRO
            + ", u." + TablaUsuarios.ID_ALCALDIA
            + ", a." + TablaAlcaldias.NOMBRE
            + ", u." + TablaUsuarios.ID_OFICIO
            + ", o." + TablaOficios.NOMBRE
            + " FROM " + TablaUsuarios.TABLA + " u"
            + " JOIN " + TablaAlcaldias.TABLA + " a ON a." + TablaAlcaldias.ID + " = u." + TablaUsuarios.ID_ALCALDIA
            + " JOIN " + TablaOficios.TABLA + " o ON o." + TablaOficios.ID + " = u." + TablaUsuarios.ID_OFICIO;

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    /** Guarda un usuario nuevo y regresa su id (o -1 si falló). */
    public long insertar(Usuario usuario) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.ID_TIPO_USUARIO, usuario.getIdTipoUsuario());
        valores.put(TablaUsuarios.NOMBRE, usuario.getNombre());
        valores.put(TablaUsuarios.CORREO, usuario.getCorreo());
        valores.put(TablaUsuarios.CONTRASENA, usuario.getContrasena());
        valores.put(TablaUsuarios.TELEFONO, usuario.getTelefono());
        valores.put(TablaUsuarios.CURP, usuario.getCurp());
        valores.put(TablaUsuarios.ID_ALCALDIA, usuario.getIdAlcaldia());
        valores.put(TablaUsuarios.ID_OFICIO, usuario.getIdOficio());
        valores.put(TablaUsuarios.ESTATUS, usuario.getEstatus());
        valores.put(TablaUsuarios.FECHA_REGISTRO, usuario.getFechaRegistro());
        return baseDatos.getWritableDatabase().insert(TablaUsuarios.TABLA, null, valores);
    }

    public Usuario buscarPorId(int idUsuario) {
        return buscarUno("u." + TablaUsuarios.ID + " = ?", String.valueOf(idUsuario));
    }

    /** El correo se compara en minúsculas. */
    public Usuario buscarPorCorreo(String correo) {
        return buscarUno("LOWER(u." + TablaUsuarios.CORREO + ") = LOWER(?)", correo);
    }

    public Usuario buscarPorTelefono(String telefono) {
        return buscarUno("u." + TablaUsuarios.TELEFONO + " = ?", telefono);
    }

    public Usuario buscarPorCurp(String curp) {
        return buscarUno("UPPER(u." + TablaUsuarios.CURP + ") = UPPER(?)", curp);
    }

    /** ¿Ese teléfono ya lo tiene OTRO usuario? (para validar al editar el perfil). */
    public boolean telefonoUsadoPorOtro(String telefono, int idUsuario) {
        String[] columnas = {TablaUsuarios.ID};
        String filtro = TablaUsuarios.TELEFONO + " = ? AND " + TablaUsuarios.ID + " <> ?";
        String[] valores = {telefono, String.valueOf(idUsuario)};
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        try (Cursor fila = bd.query(TablaUsuarios.TABLA, columnas, filtro, valores, null, null, null, "1")) {
            return fila.moveToFirst();
        }
    }

    /** Cambia nombre y teléfono. Regresa true si se actualizó. */
    public boolean actualizarPerfil(int idUsuario, String nombre, String telefono) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.NOMBRE, nombre);
        valores.put(TablaUsuarios.TELEFONO, telefono);
        return actualizar(idUsuario, valores);
    }

    /** Guarda la ruta del archivo de la foto (en la memoria interna de la app). */
    public boolean actualizarFoto(int idUsuario, String rutaFoto) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.RUTA_FOTO, rutaFoto);
        return actualizar(idUsuario, valores);
    }

    public boolean actualizarEstatus(int idUsuario, String estatus) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.ESTATUS, estatus);
        return actualizar(idUsuario, valores);
    }

    // ── Ayudas ─────────────────────────────────────────────────────────────

    private boolean actualizar(int idUsuario, ContentValues valores) {
        int filas = baseDatos.getWritableDatabase().update(TablaUsuarios.TABLA, valores,
                TablaUsuarios.ID + " = ?", new String[]{String.valueOf(idUsuario)});
        return filas > 0;
    }

    private Usuario buscarUno(String filtro, String valor) {
        String sql = SELECT_USUARIO + " WHERE " + filtro + " LIMIT 1";
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        try (Cursor fila = bd.rawQuery(sql, new String[]{valor})) {
            return fila.moveToFirst() ? leer(fila) : null;
        }
    }

    private static Usuario leer(Cursor fila) {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(Cursores.entero(fila, TablaUsuarios.ID));
        usuario.setIdTipoUsuario(Cursores.entero(fila, TablaUsuarios.ID_TIPO_USUARIO));
        usuario.setNombre(Cursores.texto(fila, TablaUsuarios.NOMBRE));
        usuario.setCorreo(Cursores.texto(fila, TablaUsuarios.CORREO));
        usuario.setContrasena(Cursores.texto(fila, TablaUsuarios.CONTRASENA));
        usuario.setTelefono(Cursores.texto(fila, TablaUsuarios.TELEFONO));
        usuario.setCurp(Cursores.texto(fila, TablaUsuarios.CURP));
        usuario.setRutaFoto(Cursores.texto(fila, TablaUsuarios.RUTA_FOTO));
        usuario.setEstatus(Cursores.texto(fila, TablaUsuarios.ESTATUS));
        usuario.setFechaRegistro(Cursores.texto(fila, TablaUsuarios.FECHA_REGISTRO));
        usuario.setIdAlcaldia(Cursores.entero(fila, TablaUsuarios.ID_ALCALDIA));
        usuario.setNombreAlcaldia(Cursores.texto(fila, TablaAlcaldias.NOMBRE));
        usuario.setIdOficio(Cursores.entero(fila, TablaUsuarios.ID_OFICIO));
        usuario.setNombreOficio(Cursores.texto(fila, TablaOficios.NOMBRE));
        return usuario;
    }
}
