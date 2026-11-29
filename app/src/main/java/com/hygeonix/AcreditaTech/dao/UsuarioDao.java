package com.hygeonix.AcreditaTech.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaAlcaldias;
import com.hygeonix.AcreditaTech.database.ContratoBD.TablaOficios;
import com.hygeonix.AcreditaTech.database.ContratoBD.TablaUsuarios;
import com.hygeonix.AcreditaTech.modelo.Usuario;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

public class UsuarioDao {

    private static final String TABLAS_USUARIO = TablaUsuarios.TABLA + " u"
            + " JOIN " + TablaAlcaldias.TABLA + " a ON a." + TablaAlcaldias.ID + " = u." + TablaUsuarios.ID_ALCALDIA
            + " JOIN " + TablaOficios.TABLA + " o ON o." + TablaOficios.ID + " = u." + TablaUsuarios.ID_OFICIO;

    private static final String[] COLUMNAS_USUARIO = {
            "u." + TablaUsuarios.ID, "u." + TablaUsuarios.ID_TIPO_USUARIO, "u." + TablaUsuarios.NOMBRE,
            "u." + TablaUsuarios.CORREO, "u." + TablaUsuarios.CONTRASENA, "u." + TablaUsuarios.TELEFONO,
            "u." + TablaUsuarios.CURP, "u." + TablaUsuarios.RUTA_FOTO, "u." + TablaUsuarios.ESTATUS,
            "u." + TablaUsuarios.FECHA_REGISTRO, "u." + TablaUsuarios.ID_ALCALDIA, "a." + TablaAlcaldias.NOMBRE,
            "u." + TablaUsuarios.ID_OFICIO, "o." + TablaOficios.NOMBRE
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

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

    public Usuario buscarPorCorreo(String correo) {
        return buscarUno("LOWER(u." + TablaUsuarios.CORREO + ") = LOWER(?)", correo);
    }

    public Usuario buscarPorTelefono(String telefono) {
        return buscarUno("u." + TablaUsuarios.TELEFONO + " = ?", telefono);
    }

    public Usuario buscarPorCurp(String curp) {
        return buscarUno("UPPER(u." + TablaUsuarios.CURP + ") = UPPER(?)", curp);
    }

    public boolean telefonoUsadoPorOtro(String telefono, int idUsuario) {
        String[] columnas = {TablaUsuarios.ID};
        String filtro = TablaUsuarios.TELEFONO + " = ? AND " + TablaUsuarios.ID + " <> ?";
        String[] valores = {telefono, String.valueOf(idUsuario)};
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TablaUsuarios.TABLA, columnas, filtro, valores, null, null, null, "1");
        try {
            return fila.moveToFirst();
        } finally {
            fila.close();
        }
    }

    public boolean actualizarPerfil(int idUsuario, String nombre, String telefono) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.NOMBRE, nombre);
        valores.put(TablaUsuarios.TELEFONO, telefono);
        return actualizar(idUsuario, valores);
    }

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

    private boolean actualizar(int idUsuario, ContentValues valores) {
        int filas = baseDatos.getWritableDatabase().update(TablaUsuarios.TABLA, valores,
                TablaUsuarios.ID + " = ?", new String[]{String.valueOf(idUsuario)});
        return filas > 0;
    }

    private Usuario buscarUno(String filtro, String valor) {
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TABLAS_USUARIO, COLUMNAS_USUARIO, filtro, new String[]{valor},
                null, null, null, "1");
        try {
            return fila.moveToFirst() ? leer(fila) : null;
        } finally {
            fila.close();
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
