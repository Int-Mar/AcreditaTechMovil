package com.hygeonix.AcreditaTech.modelo;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class AvanceResponse implements Parcelable {

    private int porcentaje;
    private String estatus;
    private Prueba tecnica = new Prueba();
    private Prueba salud = new Prueba();

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public AvanceResponse() { }

    // Regresa y cambia el porcentaje de avance del usuario.
    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }

    // Regresa y cambia el estatus del usuario.
    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    // Regresa y cambia el resumen de la prueba técnica; si llega vacío, pone uno en blanco.
    public Prueba getTecnica() { return tecnica; }
    public void setTecnica(Prueba tecnica) { this.tecnica = tecnica != null ? tecnica : new Prueba(); }

    // Regresa y cambia el resumen de la prueba de salud; si llega vacío, pone uno en blanco.
    public Prueba getSalud() { return salud; }
    public void setSalud(Prueba salud) { this.salud = salud != null ? salud : new Prueba(); }

    // Arma el objeto de nuevo leyendo sus datos del paquete en el mismo orden en que se guardaron. Así se
    // puede mandar de una pantalla a otra.
    protected AvanceResponse(Parcel paquete) {
        porcentaje = paquete.readInt();
        estatus = paquete.readString();
        tecnica = new Prueba(paquete);
        salud = new Prueba(paquete);
    }

    // Guarda los datos del objeto en un paquete, uno por uno y en orden, para mandarlo a otra pantalla.
    @Override
    public void writeToParcel(@NonNull Parcel paquete, int opciones) {
        paquete.writeInt(porcentaje);
        paquete.writeString(estatus);
        tecnica.escribir(paquete);
        salud.escribir(paquete);
    }

    // Este método lo pide Android para los paquetes; aquí no se usa nada especial, por eso regresa cero.
    @Override
    public int describeContents() {
        return 0;
    }

    // Le dice a Android cómo volver a armar este objeto cuando lo recibe en otra pantalla, y cómo crear una
    // lista de ellos.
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

    public static class Prueba {

        private Double calificacion;
        private String estado;
        private boolean aprobada;
        private int intentos;

        // Crea el resumen de una prueba vacío.
        public Prueba() { }

        // Crea el resumen de una prueba con su calificación, su estado, si está aprobada y cuántos intentos
        // lleva.
        public Prueba(Double calificacion, String estado, boolean aprobada, int intentos) {
            this.calificacion = calificacion;
            this.estado = estado;
            this.aprobada = aprobada;
            this.intentos = intentos;
        }

        // Regresa y cambia la calificación de la prueba.
        public Double getCalificacion() { return calificacion; }
        public void setCalificacion(Double calificacion) { this.calificacion = calificacion; }

        // Regresa y cambia el estado de la prueba.
        public String getEstado() { return estado; }
        public void setEstado(String estado) { this.estado = estado; }

        // Dice y cambia si la prueba está aprobada.
        public boolean isAprobada() { return aprobada; }
        public void setAprobada(boolean aprobada) { this.aprobada = aprobada; }

        // Regresa y cambia cuántos intentos lleva la prueba.
        public int getIntentos() { return intentos; }
        public void setIntentos(int intentos) { this.intentos = intentos; }

        // Arma el resumen de una prueba leyendo sus datos del paquete. Primero lee si trae calificación,
        // porque puede venir vacía.
        Prueba(Parcel paquete) {
            boolean tieneCalificacion = paquete.readInt() == 1;
            double valor = paquete.readDouble();
            calificacion = tieneCalificacion ? valor : null;
            estado = paquete.readString();
            aprobada = paquete.readInt() == 1;
            intentos = paquete.readInt();
        }

        // Guarda el resumen de la prueba en el paquete. Primero anota si trae calificación, porque puede
        // venir vacía.
        void escribir(Parcel paquete) {
            paquete.writeInt(calificacion != null ? 1 : 0);
            paquete.writeDouble(calificacion != null ? calificacion : 0);
            paquete.writeString(estado);
            paquete.writeInt(aprobada ? 1 : 0);
            paquete.writeInt(intentos);
        }
    }
}
