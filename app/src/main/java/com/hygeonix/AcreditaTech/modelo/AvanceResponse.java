package com.hygeonix.AcreditaTech.modelo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * Avance del trabajador (lo regresa AvanceServicio.verAvance).
 *
 * Es Parcelable para que MenuActivity lo mande completo a TestResultActivity
 * dentro del Intent, y esa pantalla no tenga que volver a pedirlo.
 */
public class AvanceResponse implements Parcelable {

    /** 0, 50 o 100: cada prueba aprobada suma 50. */
    private int porcentaje;
    /** "En Diagnóstico", "Preparación Completada" o "Vencida". */
    private String estatus;
    private Prueba tecnica = new Prueba();
    /** En salud el servicio no manda la calificación, solo el estado. */
    private Prueba salud = new Prueba();

    public AvanceResponse() { }

    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public Prueba getTecnica() { return tecnica; }
    public void setTecnica(Prueba tecnica) { this.tecnica = tecnica != null ? tecnica : new Prueba(); }

    public Prueba getSalud() { return salud; }
    public void setSalud(Prueba salud) { this.salud = salud != null ? salud : new Prueba(); }

    // ── Parcelable ─────────────────────────────────────────────────────────

    protected AvanceResponse(Parcel paquete) {
        porcentaje = paquete.readInt();
        estatus = paquete.readString();
        tecnica = new Prueba(paquete);
        salud = new Prueba(paquete);
    }

    @Override
    public void writeToParcel(@NonNull Parcel paquete, int opciones) {
        paquete.writeInt(porcentaje);
        paquete.writeString(estatus);
        tecnica.escribir(paquete);
        salud.escribir(paquete);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<AvanceResponse> CREATOR = new Creator<AvanceResponse>() {
        @Override
        public AvanceResponse createFromParcel(Parcel paquete) {
            return new AvanceResponse(paquete);
        }

        @Override
        public AvanceResponse[] newArray(int cantidad) {
            return new AvanceResponse[cantidad];
        }
    };

    /** Resumen de una prueba (técnica o salud). */
    public static class Prueba {

        /** Solo viene en la técnica; en salud es null. */
        private Double calificacion;
        /** "Pendiente", "Aprobado", "Apto", "No Aprobado"... */
        private String estado;
        private boolean aprobada;
        private int intentos;

        public Prueba() { }

        public Prueba(Double calificacion, String estado, boolean aprobada, int intentos) {
            this.calificacion = calificacion;
            this.estado = estado;
            this.aprobada = aprobada;
            this.intentos = intentos;
        }

        public Double getCalificacion() { return calificacion; }
        public void setCalificacion(Double calificacion) { this.calificacion = calificacion; }

        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        public boolean isAprobada() { return aprobada; }
        public void setAprobada(boolean aprobada) { this.aprobada = aprobada; }

        public int getIntentos() { return intentos; }
        public void setIntentos(int intentos) { this.intentos = intentos; }

        /** Lee la prueba en el mismo orden en que {@link #escribir} la guardó. */
        Prueba(Parcel paquete) {
            boolean tieneCalificacion = paquete.readInt() == 1;
            double valor = paquete.readDouble();
            calificacion = tieneCalificacion ? valor : null;
            estado = paquete.readString();
            aprobada = paquete.readInt() == 1;
            intentos = paquete.readInt();
        }

        void escribir(Parcel paquete) {
            paquete.writeInt(calificacion != null ? 1 : 0);
            paquete.writeDouble(calificacion != null ? calificacion : 0);
            paquete.writeString(estado);
            paquete.writeInt(aprobada ? 1 : 0);
            paquete.writeInt(intentos);
        }
    }
}
