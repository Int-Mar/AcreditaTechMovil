package com.hygeonix.AcreditaTech.database;

import android.database.Cursor;

/** Atajos para leer una columna del Cursor por su nombre (los usan los DAOs). */
final class Cursores {

    private Cursores() { }

    static int entero(Cursor fila, String columna) {
        return fila.getInt(fila.getColumnIndexOrThrow(columna));
    }

    static double decimal(Cursor fila, String columna) {
        return fila.getDouble(fila.getColumnIndexOrThrow(columna));
    }

    static String texto(Cursor fila, String columna) {
        int posicion = fila.getColumnIndexOrThrow(columna);
        return fila.isNull(posicion) ? null : fila.getString(posicion);
    }
}
