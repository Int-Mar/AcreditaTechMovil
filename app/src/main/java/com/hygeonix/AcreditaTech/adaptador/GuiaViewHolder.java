package com.hygeonix.AcreditaTech.adaptador;

import android.content.Context;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Guia;

public class GuiaViewHolder extends RecyclerView.ViewHolder {

    private final TextView txtNumero;
    private final TextView txtTema;
    private final TextView txtTitulo;
    private final TextView txtContenido;
    private final ImageButton btnFavorita;

    // Busca y guarda las partes de la tarjeta de una guía: el número, el tema, el título, el contenido y la
    // estrella.
    public GuiaViewHolder(@NonNull View vista) {
        super(vista);
        txtNumero = vista.findViewById(R.id.txtGuiaNumero);
        txtTema = vista.findViewById(R.id.txtGuiaTema);
        txtTitulo = vista.findViewById(R.id.txtGuiaTitulo);
        txtContenido = vista.findViewById(R.id.txtGuiaContenido);
        btnFavorita = vista.findViewById(R.id.btnGuiaFavorita);
    }

    // Regresa el botón de la estrella para poder decirle qué hacer al tocarlo.
    public ImageButton botonFavorita() {
        return btnFavorita;
    }

    // Llena la tarjeta con los datos de la guía: el número de guía de cuántas hay, el tema, el título y el
    // contenido. Pone la estrella llena si es favorita o vacía si no lo es.
    public void mostrar(Guia guia, int posicion, int total) {
        Context contexto = itemView.getContext();

        String numero = contexto.getString(R.string.guia_numero, posicion + 1, total);
        if (tieneTexto(guia.getCodigoTema())) numero += " · " + guia.getCodigoTema().trim();
        txtNumero.setText(numero);

        txtTema.setText(tieneTexto(guia.getTema()) ? guia.getTema().trim()
                : contexto.getString(R.string.guia_generica, posicion + 1));

        mostrarSiHay(txtTitulo, guia.getTitulo());
        mostrarSiHay(txtContenido, guia.getContenido());

        btnFavorita.setImageResource(guia.isFavorita() ? R.drawable.ic_estrella_llena : R.drawable.ic_estrella_vacia);
        btnFavorita.setContentDescription(contexto.getString(
                guia.isFavorita() ? R.string.guia_quitar_favorita : R.string.guia_marcar_favorita));
    }

    // Dice si un texto tiene algo escrito y no solo espacios.
    private static boolean tieneTexto(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    // Si el texto tiene algo, lo escribe y lo muestra; si no, esconde ese espacio.
    private static void mostrarSiHay(TextView vista, String texto) {
        if (tieneTexto(texto)) {
            vista.setText(texto.trim());
            vista.setVisibility(View.VISIBLE);
        } else {
            vista.setVisibility(View.GONE);
        }
    }
}
