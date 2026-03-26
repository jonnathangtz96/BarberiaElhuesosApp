package com.gtdigital.barberiahuesos;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class BarberAdapter extends RecyclerView.Adapter<BarberAdapter.BarberViewHolder> {

    private List<Barbero> listaBarberos;
    private int itemSeleccionado = -1; // Guarda qué barbero se tocó
    private OnBarberClickListener listener;

    // Interfaz para avisarle a la Activity quién fue seleccionado
    public interface OnBarberClickListener {
        void onBarberClick(Barbero barbero);
    }

    public BarberAdapter(List<Barbero> listaBarberos, OnBarberClickListener listener) {
        this.listaBarberos = listaBarberos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BarberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_barber, parent, false);
        return new BarberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BarberViewHolder holder, int position) {
        Barbero barbero = listaBarberos.get(position);

        holder.tvNombre.setText(barbero.nombre);

        // Cargamos la foto con Glide (Circular)
        Glide.with(holder.itemView.getContext())
                .load(barbero.urlFoto)
                .circleCrop()
                .placeholder(R.drawable.logo_dorado) // Imagen mientras carga o si falla
                .into(holder.ivFoto);

        // LÓGICA DE SELECCIÓN: Si este es el item tocado, activamos el borde dorado
        if (itemSeleccionado == position) {
            holder.ivFoto.setBackgroundResource(R.drawable.barber_photo_bg); // Tu drawable de borde dorado
            holder.tvNombre.setTextColor(Color.parseColor("#D4AF37")); // Texto dorado
        } else {
            holder.ivFoto.setBackground(null); // Sin borde
            holder.tvNombre.setTextColor(Color.WHITE); // Texto blanco
        }

        // Evento de clic
        holder.itemView.setOnClickListener(v -> {
            int anterior = itemSeleccionado;
            itemSeleccionado = holder.getAdapterPosition();

            // Refrescamos solo los items que cambiaron para ahorrar memoria
            notifyItemChanged(anterior);
            notifyItemChanged(itemSeleccionado);

            if (listener != null) {
                listener.onBarberClick(barbero);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaBarberos.size();
    }

    public static class BarberViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFoto;
        TextView tvNombre;

        public BarberViewHolder(@NonNull View itemView) {
            super(itemView);
            ivFoto = itemView.findViewById(R.id.iv_barber_photo);
            tvNombre = itemView.findViewById(R.id.tv_barber_name);
        }
    }
}