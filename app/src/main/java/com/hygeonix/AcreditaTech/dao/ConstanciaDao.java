package com.hygeonix.AcreditaTech.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaConstancias;
import com.hygeonix.AcreditaTech.modelo.PreConstancia;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

public class ConstanciaDao {

    private static final String[] COLUMNAS = {
            TablaConstancias.ID, TablaConstancias.ID_EVALUACION, TablaConstancias.ID_USUARIO,
            TablaConstancias.CODIGO, TablaConstancias.FECHA_EMISION,
            TablaConstancias.FECHA_VENCIMIENTO, TablaConstancias.FIRMA
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    // Busca la constancia más reciente del usuario. Si la encuentra, la regresa; si no, regresa vacío. Al
    // final cierra la lectura.
    public PreConstancia buscarDeUsuario(int idUsuario) {
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TablaConstancias.TABLA, COLUMNAS,
                TablaConstancias.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)},
                null, null, TablaConstancias.ID + " DESC", "1");
        try {
            return fila.moveToFirst() ? leer(fila) : null;
        } finally {
            fila.close();
        }
    }

    // Guarda una constancia nueva en la base de datos con todos sus datos y regresa su número nuevo.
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

    // Borra de la base de datos las constancias del usuario y regresa cuántas borró.
    public int borrarDeUsuario(int idUsuario) {
        return baseDatos.getWritableDatabase().delete(TablaConstancias.TABLA,
                TablaConstancias.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)});
    }

    // Convierte la fila que se está leyendo en una constancia con todos sus datos.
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
