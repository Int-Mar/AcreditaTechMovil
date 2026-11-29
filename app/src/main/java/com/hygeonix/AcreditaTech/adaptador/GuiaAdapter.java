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
        void alTocar(@NonNull Guia guia);
    }

    private final AlTocarGuia alTocarGuia;
    private final AlTocarGuia alTocarEstrella;

    public GuiaAdapter(@NonNull AlTocarGuia alTocarGuia, @NonNull AlTocarGuia alTocarEstrella) {
        super(COMPARADOR);
        this.alTocarGuia = alTocarGuia;
        this.alTocarEstrella = alTocarEstrella;
    }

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

    @Override
    public void onBindViewHolder(@NonNull GuiaViewHolder tarjeta, int posicion) {
        tarjeta.mostrar(getItem(posicion), posicion, getItemCount());
    }
}
