package com.hygeonix.AcreditaTech.dao;

import android.database.Cursor;

final class Cursores {

    // Este constructor es privado para que nadie cree objetos de esta clase, porque solo se usan sus métodos
    // directamente.
    private Cursores() { }

    // Lee un número entero de la columna indicada en la fila actual.
    static int entero(Cursor fila, String columna) {
        return fila.getInt(fila.getColumnIndexOrThrow(columna));
    }

    // Lee un número con decimales de la columna indicada en la fila actual.
    static double decimal(Cursor fila, String columna) {
        return fila.getDouble(fila.getColumnIndexOrThrow(columna));
    }

    // Lee un texto de la columna indicada en la fila actual. Si está vacío, regresa vacío.
    static String texto(Cursor fila, String columna) {
        int posicion = fila.getColumnIndexOrThrow(columna);
        return fila.isNull(posicion) ? null : fila.getString(posicion);
    }
}
