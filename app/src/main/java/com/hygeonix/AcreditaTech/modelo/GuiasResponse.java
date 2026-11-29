package com.hygeonix.AcreditaTech.modelo;

import java.util.ArrayList;
import java.util.List;

public class GuiasResponse {

    private List<Guia> guias = new ArrayList<>();

    public GuiasResponse() { }

    public GuiasResponse(List<Guia> guias) {
        setGuias(guias);
    }

    public List<Guia> getGuias() { return guias; }
    public void setGuias(List<Guia> guias) { this.guias = guias != null ? guias : new ArrayList<>(); }
}
