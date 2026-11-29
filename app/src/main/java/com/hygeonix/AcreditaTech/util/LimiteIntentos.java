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

    // Crea el contador de intentos diciendo cuánto tiempo dura cada ronda y cuántos intentos se permiten en
    // ese tiempo.
    public LimiteIntentos(long ventanaMs, int maximo) {
        this.ventanaMs = ventanaMs;
        this.maximo = maximo;
    }

    // Cuenta un intento más para esa persona y dice si todavía puede intentar. Si ya pasó el tiempo de la
    // ronda, empieza a contar de nuevo.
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

    // Borra los contadores viejos cuyo tiempo ya pasó, para no llenar la memoria.
    private void limpiar(long ahora) {
        Iterator<Map.Entry<String, Registro>> it = registros.entrySet().iterator();
        while (it.hasNext()) {
            if (ahora - it.next().getValue().inicio > ventanaMs) it.remove();
        }
    }
}
