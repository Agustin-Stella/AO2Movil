package Stella406.ao1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ContactosAdapter extends RecyclerView.Adapter<ContactosAdapter.ViewHolder> {

    // interfaz para manejar acciones de editar o eliminar
    public interface OnItemActionListener {
        void onEditar(ContactoModel contacto);
        void onEliminar(ContactoModel contacto);
    }

    private final Context context;
    private final List<ContactoModel> listaContactos;
    private final OnItemActionListener listener;

    // constructor que recibe el contexto, la lista y el listener
    public ContactosAdapter(Context context, List<ContactoModel> listaContactos, OnItemActionListener listener) {
        this.context = context;
        this.listaContactos = listaContactos;
        this.listener = listener;
    }


    // crea un nuevo ViewHolder inflando el layout del item_contacto
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_contacto, parent, false);
        return new ViewHolder(view);
    }

    // asigna los datos de un contacto a cada vista del item
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContactoModel contacto = listaContactos.get(position);

        String nombreCompleto = contacto.getNombre() + " " + contacto.getApellido();
        holder.tvNombre.setText(nombreCompleto);
        holder.tvTelefono.setText(contacto.getTelefono());

        // menú (editar o eliminar)
        holder.btnOpciones.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.btnOpciones);
            popup.getMenu().add(0, 1, 0, "Editar");
            popup.getMenu().add(0, 2, 1, "Eliminar");

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == 1) {
                    listener.onEditar(contacto);
                    return true;
                } else if (item.getItemId() == 2) {
                    listener.onEliminar(contacto);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    // devuelve la cantidad total de contactos
    @Override
    public int getItemCount() {
        return listaContactos.size();
    }

    // clase interna que representa cada fila del RecyclerView
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvTelefono;
        ImageButton btnOpciones;

        // vincula las vistas del layout con el código
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvTelefono = itemView.findViewById(R.id.tvTelefono);
            btnOpciones = itemView.findViewById(R.id.btnOpciones);
        }
    }
}
