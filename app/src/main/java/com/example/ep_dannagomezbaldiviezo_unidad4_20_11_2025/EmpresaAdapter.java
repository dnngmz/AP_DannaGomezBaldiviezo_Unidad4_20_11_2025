package com.example.ep_dannagomezbaldiviezo_unidad4_20_11_2025;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import java.util.List;

public class EmpresaAdapter extends ArrayAdapter<Empresa> {

    private Context context;
    private List<Empresa> empresas;

    public EmpresaAdapter(Context context, List<Empresa> empresas) {
        super(context, 0, empresas);
        this.context = context;
        this.empresas = empresas;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_empresa, parent, false);
        }

        Empresa e = empresas.get(position);

        // Referencias
        TextView nombre = convertView.findViewById(R.id.nombre);
        TextView id = convertView.findViewById(R.id.id);
        TextView telefono = convertView.findViewById(R.id.telefono);
        TextView domicilio = convertView.findViewById(R.id.domicilio);
        TextView observaciones = convertView.findViewById(R.id.observaciones);
        TextView contacto = convertView.findViewById(R.id.contacto);
        TextView abreviatura = convertView.findViewById(R.id.abreviatura);
        ImageView btnOpciones = convertView.findViewById(R.id.btnOpciones);

        nombre.setText(e.getNombre());
        id.setText("Id: " + e.getIdEmpresa());
        telefono.setText("Telefono: " + e.getTelefono());
        domicilio.setText("Domicilio: " + e.getDomicilio());
        observaciones.setText("Observaciones: " + e.getObservaciones());
        contacto.setText("Contacto: " + e.getContacto());
        abreviatura.setText("Abreviatura: " + e.getAbreviatura());

        btnOpciones.setOnClickListener(v -> {
            PopupMenu menu = new PopupMenu(context, v);
            menu.getMenuInflater().inflate(R.menu.menu_empresa, menu.getMenu());

            menu.setOnMenuItemClickListener(item -> {

                if (item.getItemId() == R.id.opEditar) {
                    if (context instanceof MainActivity) {
                        ((MainActivity) context).editarEmpresa(e);
                    }
                    return true;
                }

                if (item.getItemId() == R.id.opEliminar) {
                    if (context instanceof MainActivity) {
                        ((MainActivity) context).eliminarEmpresa(e);
                    }
                    return true;
                }

                return false;
            });

            menu.show();
        });

        return convertView;
    }
}