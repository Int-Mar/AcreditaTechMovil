package com.hygeonix.AcreditaTech.servicio;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Limita cuántas veces se puede intentar iniciar sesión (seguridad/limite_intentos.js).
 * En el servidor se contaba por IP; en la app se cuenta por CORREO: si alguien se
 * equivoca muchas veces con un correo, solo ese correo queda bloqueado un rato y
 * los demás pueden seguir entrando.
 *
 * Los contadores viven en memoria: si se cierra la app, empiezan de cero.
 */
public class LimiteIntentos {

    /** Intentos de una clave (un correo) dentro de la ventana de tiempo actual. */
    private static class Registro {
        long inicio;
        int cuenta;
    }

    private final long ventanaMs;
    private final int maximo;
    /** correo → sus intentos. */
    private final Map<String, Registro> registros = new HashMap<>();

    public LimiteIntentos(long ventanaMs, int maximo) {
        this.ventanaMs = ventanaMs;
        this.maximo = maximo;
    }

    /**
     * Suma un intento para esa clave. Regresa false si esa clave ya pasó del
     * máximo en esta ventana (las demás claves no se afectan).
     */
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

    /** Borra los registros cuya ventana ya pasó, para que el Map no crezca sin fin. */
    private void limpiar(long ahora) {
        Iterator<Map.Entry<String, Registro>> it = registros.entrySet().iterator();
        while (it.hasNext()) {
            if (ahora - it.next().getValue().inicio > ventanaMs) it.remove();
        }
    }
}
