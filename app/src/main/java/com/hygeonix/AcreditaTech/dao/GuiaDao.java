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

/** Todo el SQL de la tabla de guías (ctutorial). */
public class GuiaDao {

    private static final String[] COLUMNAS = {
            TablaGuias.ID, TablaGuias.ID_OFICIO, TablaGuias.ID_TIPO, TablaGuias.CODIGO, TablaGuias.CODIGO_TEMA,
            TablaGuias.TEMA, TablaGuias.TITULO, TablaGuias.CONTENIDO, TablaGuias.INFOGRAFIA
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    /**
     * Guías de un oficio, ordenadas por tipo y por id.
     *
     * @param tipo 1 = técnica, 2 = salud, null = las dos.
     */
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
        try (Cursor fila = bd.query(TablaGuias.TABLA, COLUMNAS, filtro, valores, null, null, orden)) {
            while (fila.moveToNext()) {
                guias.add(leer(fila));
            }
        }
        return guias;
    }

    /** Convierte la fila actual del cursor en un objeto Guia. */
    private static Guia leer(Cursor fila) {
        return new Guia(
                Cursores.entero(fila, TablaGuias.ID),
                Cursores.entero(fila, TablaGuias.ID_OFICIO),
                Cursores.entero(fila, TablaGuias.ID_TIPO),
                Cursores.texto(fila, TablaGuias.CODIGO),
                Cursores.texto(fila, TablaGuias.CODIGO_TEMA),
                Cursores.texto(fila, TablaGuias.TEMA),
                Cursores.texto(fila, TablaGuias.TITULO),
                Cursores.texto(fila, TablaGuias.CONTENIDO),
                Cursores.texto(fila, TablaGuias.INFOGRAFIA));
    }

    /** Los valores de una guía listos para insertarla (también los usa DatosIniciales). */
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
