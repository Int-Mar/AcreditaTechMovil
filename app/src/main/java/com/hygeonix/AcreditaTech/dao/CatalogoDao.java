package com.hygeonix.AcreditaTech.dao;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.hygeonix.AcreditaTech.database.ContratoBD.TablaAlcaldias;
import com.hygeonix.AcreditaTech.database.ContratoBD.TablaOficios;
import com.hygeonix.AcreditaTech.modelo.Catalogo;

import java.util.ArrayList;
import java.util.List;
import com.hygeonix.AcreditaTech.database.AcreditaDbHelper;
import com.hygeonix.AcreditaTech.database.ContratoBD;

/** Todo el SQL de los catálogos de alcaldías (calcaldia) y oficios (coficio). */
public class CatalogoDao {

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    public List<Catalogo> listarAlcaldias() {
        return listar(TablaAlcaldias.TABLA, TablaAlcaldias.ID, TablaAlcaldias.NOMBRE);
    }

    public List<Catalogo> listarOficios() {
        return listar(TablaOficios.TABLA, TablaOficios.ID, TablaOficios.NOMBRE);
    }

    /** ¿Existe la alcaldía con ese id? */
    public boolean existeAlcaldia(int idAlcaldia) {
        return existe(TablaAlcaldias.TABLA, TablaAlcaldias.ID, idAlcaldia);
    }

    /** ¿Existe el oficio con ese id? */
    public boolean existeOficio(int idOficio) {
        return existe(TablaOficios.TABLA, TablaOficios.ID, idOficio);
    }

    private List<Catalogo> listar(String tabla, String columnaId, String columnaNombre) {
        List<Catalogo> lista = new ArrayList<>();
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        try (Cursor fila = bd.query(tabla, new String[]{columnaId, columnaNombre},
                null, null, null, null, columnaNombre + " ASC")) {
            while (fila.moveToNext()) {
                lista.add(new Catalogo(Cursores.entero(fila, columnaId), Cursores.texto(fila, columnaNombre)));
            }
        }
        return lista;
    }

    private boolean existe(String tabla, String columnaId, int id) {
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        try (Cursor fila = bd.query(tabla, new String[]{columnaId}, columnaId + " = ?",
                new String[]{String.valueOf(id)}, null, null, null, "1")) {
            return fila.moveToFirst();
        }
    }
}
