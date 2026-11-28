package com.hygeonix.AcreditaTech.modelo;

/** Un elemento de catálogo: una alcaldía (calcaldia) o un oficio (coficio). */
public class Catalogo {
    public final int id;
    public final String nombre;

    public Catalogo(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
}
