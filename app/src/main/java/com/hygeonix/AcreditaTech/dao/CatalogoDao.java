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

public class CatalogoDao {

    private final AcreditaDbHelper baseDatos = AcreditaDbHelper.obtener();

    // Regresa la lista de todas las alcaldías, ordenadas por nombre.
    public List<Catalogo> listarAlcaldias() {
        return listar(TablaAlcaldias.TABLA, TablaAlcaldias.ID, TablaAlcaldias.NOMBRE);
    }

    // Regresa la lista de todos los oficios, ordenados por nombre.
    public List<Catalogo> listarOficios() {
        return listar(TablaOficios.TABLA, TablaOficios.ID, TablaOficios.NOMBRE);
    }

    // Dice si existe una alcaldía con ese número.
    public boolean existeAlcaldia(int idAlcaldia) {
        return existe(TablaAlcaldias.TABLA, TablaAlcaldias.ID, idAlcaldia);
    }

    // Dice si existe un oficio con ese número.
    public boolean existeOficio(int idOficio) {
        return existe(TablaOficios.TABLA, TablaOficios.ID, idOficio);
    }

    // Le pide a la base de datos el número y el nombre de todos los registros de una tabla, ordenados por
    // nombre. Los revisa uno por uno, los guarda en una lista y al final cierra la lectura.
    private List<Catalogo> listar(String tabla, String columnaId, String columnaNombre) {
        List<Catalogo> lista = new ArrayList<>();
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(tabla, new String[]{columnaId, columnaNombre},
                null, null, null, null, columnaNombre + " ASC");
        try {
            while (fila.moveToNext()) {
                lista.add(new Catalogo(Cursores.entero(fila, columnaId), Cursores.texto(fila, columnaNombre)));
            }
        } finally {
            fila.close();
        }
        return lista;
    }

    // Le pregunta a la base de datos si hay al menos un registro con ese número en la tabla. Al final cierra
    // la lectura y dice si lo encontró.
    private boolean existe(String tabla, String columnaId, int id) {
        SQLiteDatabase bd = baseDatos.getReadableDatabase();
        Cursor fila = bd.query(tabla, new String[]{columnaId}, columnaId + " = ?",
                new String[]{String.valueOf(id)}, null, null, null, "1");
        try {
            return fila.moveToFirst();
        } finally {
            fila.close();
        }
    }
}
