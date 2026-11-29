package com.hygeonix.AcreditaTech.adaptador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.hygeonix.AcreditaTech.R;
import com.hygeonix.AcreditaTech.modelo.Guia;

public class GuiaAdapter extends ListAdapter<Guia, GuiaViewHolder> {

    public interface AlTocarGuia {
        // Se llama cuando el usuario toca una guía, y recibe la guía que tocó.
        void alTocar(@NonNull Guia guia);
    }

    private final AlTocarGuia alTocarGuia;
    private final AlTocarGuia alTocarEstrella;

    // Crea el adaptador que llena la lista de guías. Recibe qué hacer cuando se toca una guía y qué hacer
    // cuando se toca su estrella.
    public GuiaAdapter(@NonNull AlTocarGuia alTocarGuia, @NonNull AlTocarGuia alTocarEstrella) {
        super(COMPARADOR);
        this.alTocarGuia = alTocarGuia;
        this.alTocarEstrella = alTocarEstrella;
    }

    // Le dice a la lista cómo saber si dos guías son la misma y si cambió algo en ellas, para que solo se
    // redibujen las que cambiaron.
    private static final DiffUtil.ItemCallback<Guia> COMPARADOR = new DiffUtil.ItemCallback<Guia>() {
        @Override
        public boolean areItemsTheSame(@NonNull Guia vieja, @NonNull Guia nueva) {
            return vieja.getIdGuia() == nueva.getIdGuia();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Guia vieja, @NonNull Guia nueva) {
            return vieja.equals(nueva);
        }
    };

    // Crea una tarjeta nueva para la lista usando el diseño de una guía. Le dice qué hacer al tocar la
    // tarjeta, que es abrir la guía, y al tocar la estrella, que es marcarla o quitarla de favoritas.
    @NonNull
    @Override
    public GuiaViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipoVista) {
        View vista = LayoutInflater.from(padre.getContext()).inflate(R.layout.item_guia, padre, false);
        GuiaViewHolder tarjeta = new GuiaViewHolder(vista);
        vista.setOnClickListener(v -> {
            int posicion = tarjeta.getBindingAdapterPosition();
            if (posicion != RecyclerView.NO_POSITION) {
                alTocarGuia.alTocar(getItem(posicion));
            }
        });
        tarjeta.botonFavorita().setOnClickListener(v -> {
            int posicion = tarjeta.getBindingAdapterPosition();
            if (posicion != RecyclerView.NO_POSITION) {
                alTocarEstrella.alTocar(getItem(posicion));
            }
        });
        return tarjeta;
    }

    // Llena la tarjeta con los datos de la guía que le toca según su lugar en la lista.
    @Override
    public void onBindViewHolder(@NonNull GuiaViewHolder tarjeta, int posicion) {
        tarjeta.mostrar(getItem(posicion), posicion, getItemCount());
    }
}
