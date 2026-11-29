package com.hygeonix.AcreditaTech.modelo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.Objects;

public class Guia implements Parcelable {

    private int idGuia;
    private int idOficio;
    private int idTipoEvaluacion;
    private String codigo;
    private String codigoTema;
    private String tema;
    private String titulo;
    private String contenido;
    private String infografia;
    private boolean favorita;

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public Guia() { }

    // Crea una guía con todos sus datos: número, oficio, tipo de prueba, código, tema, título, contenido e
    // infografía.
    public Guia(int idGuia, int idOficio, int idTipoEvaluacion, String codigo, String codigoTema,
                String tema, String titulo, String contenido, String infografia) {
        this.idGuia = idGuia;
        this.idOficio = idOficio;
        this.idTipoEvaluacion = idTipoEvaluacion;
        this.codigo = codigo;
        this.codigoTema = codigoTema;
        this.tema = tema;
        this.titulo = titulo;
        this.contenido = contenido;
        this.infografia = infografia;
    }

    // Regresa y cambia el número de la guía.
    public int getIdGuia() { return idGuia; }
    public void setIdGuia(int idGuia) { this.idGuia = idGuia; }

    // Regresa y cambia el oficio al que pertenece la guía.
    public int getIdOficio() { return idOficio; }
    public void setIdOficio(int idOficio) { this.idOficio = idOficio; }

    // Dice y cambia si la guía es de la prueba técnica o de la de salud.
    public int getIdTipoEvaluacion() { return idTipoEvaluacion; }
    public void setIdTipoEvaluacion(int idTipoEvaluacion) { this.idTipoEvaluacion = idTipoEvaluacion; }

    // Regresa y cambia el código de la guía.
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    // Regresa y cambia el código del tema.
    public String getCodigoTema() { return codigoTema; }
    public void setCodigoTema(String codigoTema) { this.codigoTema = codigoTema; }

    // Regresa y cambia el tema de la guía.
    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    // Regresa y cambia el título de la guía.
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    // Regresa y cambia el contenido de la guía.
    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    // Regresa y cambia la infografía sugerida de la guía.
    public String getInfografia() { return infografia; }
    public void setInfografia(String infografia) { this.infografia = infografia; }

    // Dice y cambia si la guía es favorita.
    public boolean isFavorita() { return favorita; }
    public void setFavorita(boolean favorita) { this.favorita = favorita; }

    // Arma el objeto de nuevo leyendo sus datos del paquete en el mismo orden en que se guardaron. Así se
    // puede mandar de una pantalla a otra.
    protected Guia(Parcel paquete) {
        idGuia = paquete.readInt();
        idOficio = paquete.readInt();
        idTipoEvaluacion = paquete.readInt();
        codigo = paquete.readString();
        codigoTema = paquete.readString();
        tema = paquete.readString();
        titulo = paquete.readString();
        contenido = paquete.readString();
        infografia = paquete.readString();
        favorita = paquete.readByte() != 0;
    }

    // Guarda los datos del objeto en un paquete, uno por uno y en orden, para mandarlo a otra pantalla.
    @Override
    public void writeToParcel(@NonNull Parcel paquete, int opciones) {
        paquete.writeInt(idGuia);
        paquete.writeInt(idOficio);
        paquete.writeInt(idTipoEvaluacion);
        paquete.writeString(codigo);
        paquete.writeString(codigoTema);
        paquete.writeString(tema);
        paquete.writeString(titulo);
        paquete.writeString(contenido);
        paquete.writeString(infografia);
        paquete.writeByte((byte) (favorita ? 1 : 0));
    }

    // Este método lo pide Android para los paquetes; aquí no se usa nada especial, por eso regresa cero.
    @Override
    public int describeContents() {
        return 0;
    }

    // Le dice a Android cómo volver a armar este objeto cuando lo recibe en otra pantalla, y cómo crear una
    // lista de ellos.
    public static final Creator<Guia> CREATOR = new Creator<Guia>() {
        @Override
        public Guia createFromParcel(Parcel paquete) {
            return new Guia(paquete);
        }

        @Override
        public Guia[] newArray(int cantidad) {
            return new Guia[cantidad];
        }
    };

    // Dice si dos guías son iguales comparando todos sus datos, incluso si es favorita. Sirve para que la
    // lista sepa cuándo redibujar una tarjeta.
    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (!(otro instanceof Guia)) return false;
        Guia g = (Guia) otro;
        return idGuia == g.idGuia
                && idOficio == g.idOficio
                && idTipoEvaluacion == g.idTipoEvaluacion
                && Objects.equals(codigo, g.codigo)
                && Objects.equals(codigoTema, g.codigoTema)
                && Objects.equals(tema, g.tema)
                && Objects.equals(titulo, g.titulo)
                && Objects.equals(contenido, g.contenido)
                && Objects.equals(infografia, g.infografia)
                && favorita == g.favorita;
    }

    // Calcula un número a partir de todos los datos de la guía. Va junto con el método de comparar.
    @Override
    public int hashCode() {
        return Objects.hash(idGuia, idOficio, idTipoEvaluacion, codigo, codigoTema,
                tema, titulo, contenido, infografia, favorita);
    }
}
