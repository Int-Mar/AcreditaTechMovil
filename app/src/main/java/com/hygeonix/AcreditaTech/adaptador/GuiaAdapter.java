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

/**
 * Adaptador de la lista de guías (RecyclerView de DetalleGuiaActivity).
 *
 * - Usa ListAdapter + DiffUtil: al llegar una lista nueva solo se redibujan las
 *   tarjetas que cambiaron (no toda la lista como notifyDataSetChanged).
 * - Al tocar una tarjeta avisa con el objeto Guia COMPLETO, así la siguiente
 *   pantalla no tiene que volver a consultar la base de datos.
 */
public class GuiaAdapter extends ListAdapter<Guia, GuiaViewHolder> {

    /** Lo que pasa al tocar una guía (lo decide la pantalla). */
    public interface AlTocarGuia {
        void alTocar(@NonNull Guia guia);
    }

    private final AlTocarGuia alTocarGuia;

    public GuiaAdapter(@NonNull AlTocarGuia alTocarGuia) {
        super(COMPARADOR);
        this.alTocarGuia = alTocarGuia;
    }

    /** Cómo sabe DiffUtil si dos guías son la misma y si cambió su contenido. */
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

    /** Se infla la tarjeta solo cuando hace falta una nueva (luego se recicla). */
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
        return tarjeta;
    }

    @Override
    public void onBindViewHolder(@NonNull GuiaViewHolder tarjeta, int posicion) {
        tarjeta.mostrar(getItem(posicion), posicion, getItemCount());
    }
}
