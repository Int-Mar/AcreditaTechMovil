package com.hygeonix.AcreditaTech.util;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class LimiteIntentos {

    private static class Registro {
        long inicio;
        int cuenta;
    }

    private final long ventanaMs;
    private final int maximo;
    private final Map<String, Registro> registros = new HashMap<>();

    public LimiteIntentos(long ventanaMs, int maximo) {
        this.ventanaMs = ventanaMs;
        this.maximo = maximo;
    }

    public synchronized boolean permitir(String clave) {
        long ahora = System.currentTimeMillis();
        limpiar(ahora);

        Registro registro = registros.get(clave);
        if (registro == null || ahora - registro.inicio > ventanaMs) {
            registro = new Registro();
            registro.inicio = ahora;
            registros.put(clave, registro);
        }
        registro.cuenta++;
        return registro.cuenta <= maximo;
    }

    private void limpiar(long ahora) {
        Iterator<Map.Entry<String, Registro>> it = registros.entrySet().iterator();
        while (it.hasNext()) {
            if (ahora - it.next().getValue().inicio > ventanaMs) it.remove();
        }
    }
}
