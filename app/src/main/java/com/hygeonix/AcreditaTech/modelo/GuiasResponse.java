package com.hygeonix.AcreditaTech.modelo;

import java.util.ArrayList;
import java.util.List;

public class GuiasResponse {

    private List<Guia> guias = new ArrayList<>();

    // Crea un objeto vacío, sin datos, para llenarlo después.
    public GuiasResponse() { }

    // Crea la respuesta con la lista de guías que se encontraron.
    public GuiasResponse(List<Guia> guias) {
        setGuias(guias);
    }

    // Regresa y cambia la lista de guías; si llega vacía, pone una lista vacía.
    public List<Guia> getGuias() { return guias; }
    public void setGuias(List<Guia> guias) { this.guias = guias != null ? guias : new ArrayList<>(); }
}
