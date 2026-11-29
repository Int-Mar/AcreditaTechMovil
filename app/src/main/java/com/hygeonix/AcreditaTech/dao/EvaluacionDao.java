package com.hygeonix.AcreditaTech.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaEvaluaciones;
import com.hygeonix.AcreditaTech.modelo.Evaluacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

public class EvaluacionDao {

    private static final String[] COLUMNAS = {
            TablaEvaluaciones.ID, TablaEvaluaciones.ID_USUARIO, TablaEvaluaciones.TIPO,
            TablaEvaluaciones.CALIFICACION, TablaEvaluaciones.ESTADO,
            TablaEvaluaciones.INTENTOS, TablaEvaluaciones.TEMAS_DEBILES
    };

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    // Trae todas las evaluaciones del usuario, de la más nueva a la más vieja. Las revisa una por una, las
    // guarda en una lista y al final cierra la lectura.
    public List<Evaluacion> listarDeUsuario(int idUsuario) {
        List<Evaluacion> evaluaciones = new ArrayList<>();
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(TablaEvaluaciones.TABLA, COLUMNAS,
                TablaEvaluaciones.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)},
                null, null, TablaEvaluaciones.ID + " DESC");
        try {
            while (fila.moveToNext()) {
                evaluaciones.add(leer(fila));
            }
        } finally {
            fila.close();
        }
        return evaluaciones;
    }

    // Regresa a cero todas las evaluaciones del usuario: sin calificación, como pendientes, sin intentos y
    // sin temas débiles.
    public void reiniciarDeUsuario(int idUsuario, String estadoPendiente) {
        ContentValues valores = new ContentValues();
        valores.put(TablaEvaluaciones.CALIFICACION, 0);
        valores.put(TablaEvaluaciones.ESTADO, estadoPendiente);
        valores.put(TablaEvaluaciones.INTENTOS, 0);
        valores.putNull(TablaEvaluaciones.TEMAS_DEBILES);
        baseDatos.getWritableDatabase().update(TablaEvaluaciones.TABLA, valores,
                TablaEvaluaciones.ID_USUARIO + " = ?", new String[]{String.valueOf(idUsuario)});
    }

    // Convierte la fila que se está leyendo en una evaluación. Los temas débiles vienen juntos separados por
    // comas, así que los separa en una lista.
    private static Evaluacion leer(Cursor fila) {
        Evaluacion evaluacion = new Evaluacion(
                Cursores.entero(fila, TablaEvaluaciones.ID_USUARIO),
                Cursores.entero(fila, TablaEvaluaciones.TIPO),
                Cursores.decimal(fila, TablaEvaluaciones.CALIFICACION),
                Cursores.texto(fila, TablaEvaluaciones.ESTADO),
                Cursores.entero(fila, TablaEvaluaciones.INTENTOS));
        evaluacion.setIdEvaluacion(Cursores.entero(fila, TablaEvaluaciones.ID));

        String temas = Cursores.texto(fila, TablaEvaluaciones.TEMAS_DEBILES);
        if (!TextUtils.isEmpty(temas)) {
            evaluacion.setTemasDebiles(new ArrayList<>(Arrays.asList(temas.split(","))));
        }
        return evaluacion;
    }
}
