package com.hygeonix.AcreditaTech.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaConstancias;
import com.hygeonix.AcreditaTech.modelo.PreConstancia;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

/** Todo el SQL de la tabla de Pre-Constancias (mpre_constancia). */
public class ConstanciaDao {

    private static final String[] COLUMNAS = {
            TablaConstancias.ID, TablaConstancias.ID_EVALUACION, TablaConstancias.ID_USUARIO,
            TablaConstancias.CODIGO, TablaConstancias.FECHA_EMISION,
            TablaConstancias.FECHA_VENCIMIENTO, TablaConstancias.FIRMA
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    /** La Pre-Constancia más reciente del usuario, o null si no tiene. */
    public PreConstancia buscarDeUsuario(int idUsuario) {
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        try (Cursor fila = bd.query(TablaConstancias.TABLA, COLUMNAS,
                TablaConstancias.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)},
                null, null, TablaConstancias.ID + " DESC", "1")) {
            return fila.moveToFirst() ? leer(fila) : null;
        }
    }

    /** Guarda una Pre-Constancia nueva y regresa su id (o -1 si falló). */
    public long insertar(PreConstancia constancia) {
        ContentValues valores = new ContentValues();
        valores.put(TablaConstancias.ID_EVALUACION, constancia.getIdEvaluacion());
        valores.put(TablaConstancias.ID_USUARIO, constancia.getIdUsuario());
        valores.put(TablaConstancias.CODIGO, constancia.getCodigo());
        valores.put(TablaConstancias.FECHA_EMISION, constancia.getFechaEmision());
        valores.put(TablaConstancias.FECHA_VENCIMIENTO, constancia.getFechaVencimiento());
        valores.put(TablaConstancias.FIRMA, constancia.getFirmaDigital());
        return baseDatos.getWritableDatabase().insert(TablaConstancias.TABLA, null, valores);
    }

    /** Borra las Pre-Constancias del usuario (al renovar una vencida). */
    public void borrarDeUsuario(int idUsuario) {
        baseDatos.getWritableDatabase().delete(TablaConstancias.TABLA,
                TablaConstancias.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)});
    }

    private static PreConstancia leer(Cursor fila) {
        PreConstancia constancia = new PreConstancia(
                Cursores.entero(fila, TablaConstancias.ID_EVALUACION),
                Cursores.entero(fila, TablaConstancias.ID_USUARIO),
                Cursores.texto(fila, TablaConstancias.CODIGO),
                Cursores.texto(fila, TablaConstancias.FECHA_EMISION),
                Cursores.texto(fila, TablaConstancias.FECHA_VENCIMIENTO),
                Cursores.texto(fila, TablaConstancias.FIRMA));
        constancia.setIdConstancia(Cursores.entero(fila, TablaConstancias.ID));
        return constancia;
    }
}
