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

    private static final String TABLAS_USUARIO = TablaUsuarios.TABLA
            + " JOIN " + TablaAlcaldias.TABLA + " ON " + de(TablaAlcaldias.TABLA, TablaAlcaldias.ID) + " = " + de(TablaUsuarios.TABLA, TablaUsuarios.ID_ALCALDIA)
            + " JOIN " + TablaOficios.TABLA + " ON " + de(TablaOficios.TABLA, TablaOficios.ID) + " = " + de(TablaUsuarios.TABLA, TablaUsuarios.ID_OFICIO);

    private static final String[] COLUMNAS_USUARIO = {
            de(TablaUsuarios.TABLA, TablaUsuarios.ID), de(TablaUsuarios.TABLA, TablaUsuarios.ID_TIPO_USUARIO),
            de(TablaUsuarios.TABLA, TablaUsuarios.NOMBRE), de(TablaUsuarios.TABLA, TablaUsuarios.CORREO),
            de(TablaUsuarios.TABLA, TablaUsuarios.CONTRASENA), de(TablaUsuarios.TABLA, TablaUsuarios.TELEFONO),
            de(TablaUsuarios.TABLA, TablaUsuarios.CURP), de(TablaUsuarios.TABLA, TablaUsuarios.RUTA_FOTO),
            de(TablaUsuarios.TABLA, TablaUsuarios.ESTATUS), de(TablaUsuarios.TABLA, TablaUsuarios.FECHA_REGISTRO),
            de(TablaUsuarios.TABLA, TablaUsuarios.ID_ALCALDIA), de(TablaAlcaldias.TABLA, TablaAlcaldias.NOMBRE),
            de(TablaUsuarios.TABLA, TablaUsuarios.ID_OFICIO), de(TablaOficios.TABLA, TablaOficios.NOMBRE)
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    // Guarda un usuario nuevo en la base de datos con todos sus datos y regresa su número nuevo.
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

    // Busca a un usuario por su número.
    public Usuario buscarPorId(int idUsuario) {
        return buscarUno(de(TablaUsuarios.TABLA, TablaUsuarios.ID) + " = ?", String.valueOf(idUsuario));
    }

    // Busca a un usuario por su correo, sin importar mayúsculas o minúsculas.
    public Usuario buscarPorCorreo(String correo) {
        return buscarUno("LOWER(" + de(TablaUsuarios.TABLA, TablaUsuarios.CORREO) + ") = LOWER(?)", correo);
    }

    // Busca a un usuario por su teléfono.
    public Usuario buscarPorTelefono(String telefono) {
        return buscarUno(de(TablaUsuarios.TABLA, TablaUsuarios.TELEFONO) + " = ?", telefono);
    }

    // Busca a un usuario por su CURP, sin importar mayúsculas o minúsculas.
    public Usuario buscarPorCurp(String curp) {
        return buscarUno("UPPER(" + de(TablaUsuarios.TABLA, TablaUsuarios.CURP) + ") = UPPER(?)", curp);
    }

    // Dice si el teléfono ya lo tiene otro usuario que no sea el mismo. Al final cierra la lectura.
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

    // Cambia el nombre y el teléfono del usuario y dice si se pudo.
    public boolean actualizarPerfil(int idUsuario, String nombre, String telefono) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.NOMBRE, nombre);
        valores.put(TablaUsuarios.TELEFONO, telefono);
        return actualizar(idUsuario, valores);
    }

    // Guarda dónde quedó la foto del usuario y dice si se pudo.
    public boolean actualizarFoto(int idUsuario, String rutaFoto) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.RUTA_FOTO, rutaFoto);
        return actualizar(idUsuario, valores);
    }

    // Cambia el estatus del usuario y dice si se pudo.
    public boolean actualizarEstatus(int idUsuario, String estatus) {
        ContentValues valores = new ContentValues();
        valores.put(TablaUsuarios.ESTATUS, estatus);
        return actualizar(idUsuario, valores);
    }

    // Guarda los cambios que se le den en el usuario con ese número y dice si sí lo encontró.
    private boolean actualizar(int idUsuario, ContentValues valores) {
        int filas = baseDatos.getWritableDatabase().update(TablaUsuarios.TABLA, valores,
                TablaUsuarios.ID + " = ?", new String[]{String.valueOf(idUsuario)});
        return filas > 0;
    }

    // Busca a un solo usuario juntando sus datos con el nombre de su alcaldía y de su oficio. Si lo encuentra
    // lo regresa; si no, regresa vacío. Al final cierra la lectura.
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

    // Pega el nombre de la tabla con el de la columna para que la base de datos sepa de qué tabla es cada
    // columna.
    private static String de(String tabla, String columna) {
        return tabla + "." + columna;
    }

    // Convierte la fila que se está leyendo en un usuario con todos sus datos, incluyendo el nombre de su
    // alcaldía y de su oficio.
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
