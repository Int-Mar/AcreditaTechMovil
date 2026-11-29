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

    public boolean marcarFavorita(int idGuia) {
        return cambiarFavorita(idGuia, true);
    }

    public boolean quitarFavorita(int idGuia) {
        return cambiarFavorita(idGuia, false);
    }

    private boolean cambiarFavorita(int idGuia, boolean favorita) {
        ContentValues valores = new ContentValues();
        valores.put(TablaGuias.FAVORITA, favorita ? 1 : 0);
        int filas = baseDatos.getWritableDatabase().update(TablaGuias.TABLA, valores,
                TablaGuias.ID + " = ?", new String[]{String.valueOf(idGuia)});
        return filas > 0;
    }

    private static String escaparLike(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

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
