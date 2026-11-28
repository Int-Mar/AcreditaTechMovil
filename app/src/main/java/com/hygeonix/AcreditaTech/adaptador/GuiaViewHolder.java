package com.hygeonix.AcreditaTech.adaptador;

import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Guia;

/**
 * Una tarjeta de la lista de guías (layout item_guia.xml).
 * Busca sus vistas UNA sola vez (en el constructor); al reciclarse solo cambia
 * los textos en {@link #mostrar}.
 */
public class GuiaViewHolder extends RecyclerView.ViewHolder {

    private final TextView txtNumero;
    private final TextView txtTema;
    private final TextView txtTitulo;
    private final TextView txtContenido;

    public GuiaViewHolder(@NonNull View vista) {
        super(vista);
        txtNumero = vista.findViewById(R.id.txtGuiaNumero);
        txtTema = vista.findViewById(R.id.txtGuiaTema);
        txtTitulo = vista.findViewById(R.id.txtGuiaTitulo);
        txtContenido = vista.findViewById(R.id.txtGuiaContenido);
    }

    /** Pone los datos de la guía en la tarjeta. */
    public void mostrar(Guia guia, int posicion, int total) {
        Context contexto = itemView.getContext();

        String numero = contexto.getString(R.string.guia_numero, posicion + 1, total);
        if (tieneTexto(guia.getCodigoTema())) numero += " · " + guia.getCodigoTema().trim();
        txtNumero.setText(numero);

        txtTema.setText(tieneTexto(guia.getTema()) ? guia.getTema().trim()
                : contexto.getString(R.string.guia_generica, posicion + 1));

        mostrarSiHay(txtTitulo, guia.getTitulo());
        // En la lista solo se ve el inicio del texto (maxLines en item_guia.xml);
        // la guía completa se ve al tocar la tarjeta.
        mostrarSiHay(txtContenido, guia.getContenido());
    }

    private static boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    private static void mostrarSiHay(TextView vista, String texto) {
        if (tieneTexto(texto)) {
            vista.setText(texto.trim());
            vista.setVisibility(View.VISIBLE);
        } else {
            vista.setVisibility(View.GONE);
        }
    }
}
