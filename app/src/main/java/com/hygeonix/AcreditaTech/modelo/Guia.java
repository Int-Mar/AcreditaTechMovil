package com.hygeonix.AcreditaTech.modelo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.Objects;

/**
 * Una guía de estudio (tabla ctutorial).
 *
 * Es Parcelable para poder mandarla COMPLETA de una pantalla a otra dentro de un
 * Intent (DetalleGuiaActivity → GuiaDetalleActivity) sin volver a consultar la base.
 * Parcelable es el formato propio de Android: más rápido que Serializable porque
 * no usa reflexión; nosotros decimos qué se escribe y en qué orden.
 */
public class Guia implements Parcelable {

    private int idGuia;
    /** Oficio al que pertenece (1 Electricidad, 2 Plomería, 3 Carpintería, 4 Albañilería). */
    private int idOficio;
    /** 1 = técnica, 2 = salud ocupacional. */
    private int idTipoEvaluacion;
    /** Código de la guía, por ejemplo "E-G1". */
    private String codigo;
    /** Tema al que refuerza, por ejemplo "E-T1" (liga con los temas débiles del test). */
    private String codigoTema;
    private String tema;
    private String titulo;
    /** Texto de la guía. */
    private String contenido;
    private String infografia;

    public Guia() { }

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

    // ── Getters y setters ──────────────────────────────────────────────────

    public int getIdGuia() { return idGuia; }
    public void setIdGuia(int idGuia) { this.idGuia = idGuia; }

    public int getIdOficio() { return idOficio; }
    public void setIdOficio(int idOficio) { this.idOficio = idOficio; }

    public int getIdTipoEvaluacion() { return idTipoEvaluacion; }
    public void setIdTipoEvaluacion(int idTipoEvaluacion) { this.idTipoEvaluacion = idTipoEvaluacion; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getCodigoTema() { return codigoTema; }
    public void setCodigoTema(String codigoTema) { this.codigoTema = codigoTema; }

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getContenido() { return contenido; }
    public void setContenido(String contenido) { this.contenido = contenido; }

    public String getInfografia() { return infografia; }
    public void setInfografia(String infografia) { this.infografia = infografia; }

    // ── Parcelable ─────────────────────────────────────────────────────────

    /** Lee la guía del paquete, en el MISMO orden en que se escribió. */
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
    }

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
    }

    @Override
    public int describeContents() {
        return 0;
    }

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

    // ── Comparación (la usa DiffUtil en GuiaAdapter) ───────────────────────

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
                && Objects.equals(infografia, g.infografia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idGuia, idOficio, idTipoEvaluacion, codigo, codigoTema,
                tema, titulo, contenido, infografia);
    }
}
