package com.hygeonix.AcreditaTech.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaGuias;
import com.hygeonix.AcreditaTech.modelo.Guia;

import java.util.ArrayList;
import java.util.List;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

public class GuiaDao {

    private static final String[] COLUMNAS = {
            TablaGuias.ID, TablaGuias.ID_OFICIO, TablaGuias.ID_TIPO, TablaGuias.CODIGO, TablaGuias.CODIGO_TEMA,
            TablaGuias.TEMA, TablaGuias.TITULO, TablaGuias.CONTENIDO, TablaGuias.INFOGRAFIA, TablaGuias.FAVORITA
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    // Trae las guías del oficio del usuario. Si se pide un tipo, solo trae las de ese tipo. Las ordena por
    // tipo y por número, las guarda en una lista y al final cierra la lectura.
    public List<Guia> listarPorOficio(int idOficio, Integer tipo) {
        String filtro = TablaGuias.ID_OFICIO + " = ?";
        String[] valores = {String.valueOf(idOficio)};
        if (tipo != null) {
            filtro += " AND " + TablaGuias.ID_TIPO + " = ?";
            valores = new String[]{String.valueOf(idOficio), String.valueOf(tipo)};
        }
        String orden = TablaGuias.ID_TIPO + " ASC, " + TablaGuias.ID + " ASC";

        List<Guia> guias = new ArrayList<>();
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TablaGuias.TABLA, COLUMNAS, filtro, valores, null, null, orden);
        try {
            while (fila.moveToNext()) {
                guias.add(leer(fila));
            }
        } finally {
            fila.close();
        }
        return guias;
    }

    // Este método busca las guías del oficio del usuario cuyo título tenga el texto que escribió, sin
    // importar si usó mayúsculas o minúsculas. Si el usuario solo quiere ver sus favoritas, deja fuera las
    // que no lo son. Le pide a la base de datos solo las columnas que necesita, pone primero las favoritas y
    // luego ordena por título de la A a la Z. Revisa los resultados uno por uno, convierte cada uno en una
    // guía y la agrega a una lista. Al terminar cierra la lectura para no gastar memoria y regresa la lista,
    // que queda vacía si no encontró nada.
    public List<Guia> buscarPorTitulo(int idOficio, String texto, boolean soloFavoritas) {
        String filtro = TablaGuias.ID_OFICIO + " = ? AND LOWER(" + TablaGuias.TITULO + ") LIKE LOWER(?) ESCAPE '\\'";
        String[] valores = {String.valueOf(idOficio), "%" + escaparLike(texto.trim()) + "%"};
        if (soloFavoritas) {
            filtro += " AND " + TablaGuias.FAVORITA + " = ?";
            valores = new String[]{valores[0], valores[1], "1"};
        }
        String orden = TablaGuias.FAVORITA + " DESC, " + TablaGuias.TITULO + " ASC";

        List<Guia> guias = new ArrayList<>();
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TablaGuias.TABLA, COLUMNAS, filtro, valores, null, null, orden);
        try {
            while (fila.moveToNext()) {
                guias.add(leer(fila));
            }
        } finally {
            fila.close();
        }
        return guias;
    }

    // Marca una guía como favorita y dice si se pudo.
    public boolean marcarFavorita(int idGuia) {
        return cambiarFavorita(idGuia, true);
    }

    // Quita una guía de favoritas y dice si se pudo.
    public boolean quitarFavorita(int idGuia) {
        return cambiarFavorita(idGuia, false);
    }

    // Guarda en la base de datos si la guía es favorita o no, y dice si sí encontró la guía para cambiarla.
    private boolean cambiarFavorita(int idGuia, boolean favorita) {
        ContentValues valores = new ContentValues();
        valores.put(TablaGuias.FAVORITA, favorita ? 1 : 0);
        int filas = baseDatos.getWritableDatabase().update(TablaGuias.TABLA, valores,
                TablaGuias.ID + " = ?", new String[]{String.valueOf(idGuia)});
        return filas > 0;
    }

    // Prepara el texto que escribió el usuario para que los signos de por ciento, guion bajo y diagonal
    // invertida se busquen como signos normales y no cambien la búsqueda.
    private static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    // Convierte la fila que se está leyendo en una guía con todos sus datos, incluyendo si es favorita.
    private static Guia leer(Cursor fila) {
        Guia guia = new Guia(
                Cursores.entero(fila, TablaGuias.ID),
                Cursores.entero(fila, TablaGuias.ID_OFICIO),
                Cursores.entero(fila, TablaGuias.ID_TIPO),
                Cursores.texto(fila, TablaGuias.CODIGO),
                Cursores.texto(fila, TablaGuias.CODIGO_TEMA),
                Cursores.texto(fila, TablaGuias.TEMA),
                Cursores.texto(fila, TablaGuias.TITULO),
                Cursores.texto(fila, TablaGuias.CONTENIDO),
                Cursores.texto(fila, TablaGuias.INFOGRAFIA));
        guia.setFavorita(Cursores.entero(fila, TablaGuias.FAVORITA) == 1);
        return guia;
    }

    // Junta los datos de una guía en un paquete listo para guardarla en la base de datos.
    public static ContentValues aValores(Guia guia) {
        ContentValues valores = new ContentValues();
        valores.put(TablaGuias.ID_OFICIO, guia.getIdOficio());
        valores.put(TablaGuias.ID_TIPO, guia.getIdTipoEvaluacion());
        valores.put(TablaGuias.CODIGO, guia.getCodigo());
        valores.put(TablaGuias.CODIGO_TEMA, guia.getCodigoTema());
        valores.put(TablaGuias.TEMA, guia.getTema());
        valores.put(TablaGuias.TITULO, guia.getTitulo());
        valores.put(TablaGuias.CONTENIDO, guia.getContenido());
        valores.put(TablaGuias.INFOGRAFIA, guia.getInfografia());
        return valores;
    }
}
