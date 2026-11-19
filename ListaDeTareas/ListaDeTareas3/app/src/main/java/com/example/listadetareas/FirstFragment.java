package com.example.listadetareas;

import android.content.Context;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FirstFragment extends Fragment {

    private LinearLayout listaTareas;
    private EditText etNuevaTarea;
    private TextView tvContador, tvVacio;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_first, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listaTareas = view.findViewById(R.id.listaTareas);
        etNuevaTarea = view.findViewById(R.id.etNuevaTarea);
        tvContador = view.findViewById(R.id.tvContador);
        tvVacio = view.findViewById(R.id.tvVacio);
        Button btnAgregar = view.findViewById(R.id.btnAgregar);
        Button btnLimpiar = view.findViewById(R.id.btnLimpiar);

        // EVENTO 1: click en "Agregar"
        btnAgregar.setOnClickListener(v -> agregarDesdeInput());

        // EVENTO 2: tecla "Listo" del teclado
        etNuevaTarea.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                agregarDesdeInput();
                return true;
            }
            return false;
        });

        // EVENTO 3: limpiar completadas
        btnLimpiar.setOnClickListener(v -> limpiarCompletadas());

        // Tareas de ejemplo (contenido realista)
        crearTarea(getString(R.string.tarea_1));
        crearTarea(getString(R.string.tarea_2));
        crearTarea(getString(R.string.tarea_3));
        crearTarea(getString(R.string.tarea_4));
        actualizarEstado();
    }

    private void agregarDesdeInput() {
        String texto = etNuevaTarea.getText().toString().trim();
        if (texto.isEmpty()) {
            etNuevaTarea.setError(getString(R.string.error_vacio));
            return;
        }
        crearTarea(texto);
        etNuevaTarea.setText("");
        actualizarEstado();
        Toast.makeText(requireContext(), R.string.msg_agregada, Toast.LENGTH_SHORT).show();
    }

    /** Crea una fila de tarea 100% por código Java (elemento dinámico). */
    private void crearTarea(String texto) {
        Context ctx = requireContext();
        int pad = getResources().getDimensionPixelSize(R.dimen.task_padding);
        int margen = getResources().getDimensionPixelSize(R.dimen.task_margin);
        int iconSize = getResources().getDimensionPixelSize(R.dimen.delete_icon_size);

        // Contenedor horizontal
        LinearLayout fila = new LinearLayout(ctx);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setBackgroundResource(R.drawable.bg_task_item);
        fila.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFila.bottomMargin = margen;
        fila.setLayoutParams(lpFila);

        // CheckBox
        CheckBox check = new CheckBox(ctx);

        // Texto de la tarea
        TextView tvTarea = new TextView(ctx);
        tvTarea.setText(texto);
        tvTarea.setTextSize(16);
        tvTarea.setTextColor(getResources().getColor(R.color.text_primary, ctx.getTheme()));
        tvTarea.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Botón eliminar con ícono
        ImageButton btnBorrar = new ImageButton(ctx);
        btnBorrar.setImageResource(R.drawable.ic_delete);
        btnBorrar.setBackground(null);
        btnBorrar.setContentDescription(getString(R.string.cd_eliminar));
        btnBorrar.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));

        // EVENTO: tildar -> tachar texto y cambiar color
        check.setOnCheckedChangeListener((buttonView, marcado) -> {
            if (marcado) {
                tvTarea.setPaintFlags(tvTarea.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvTarea.setTextColor(getResources().getColor(R.color.text_done, ctx.getTheme()));
            } else {
                tvTarea.setPaintFlags(tvTarea.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                tvTarea.setTextColor(getResources().getColor(R.color.text_primary, ctx.getTheme()));
            }
            actualizarEstado();
        });

        // EVENTO: eliminar una tarea
        btnBorrar.setOnClickListener(v -> {
            listaTareas.removeView(fila);
            actualizarEstado();
            Toast.makeText(ctx, R.string.msg_eliminada, Toast.LENGTH_SHORT).show();
        });

        fila.addView(check);
        fila.addView(tvTarea);
        fila.addView(btnBorrar);
        listaTareas.addView(fila);
    }

    private void limpiarCompletadas() {
        int eliminadas = 0;
        for (int i = listaTareas.getChildCount() - 1; i >= 0; i--) {
            LinearLayout fila = (LinearLayout) listaTareas.getChildAt(i);
            CheckBox check = (CheckBox) fila.getChildAt(0);
            if (check.isChecked()) {
                listaTareas.removeViewAt(i);
                eliminadas++;
            }
        }
        if (eliminadas == 0) {
            Toast.makeText(requireContext(), R.string.msg_nada_limpiar, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(),
                    getString(R.string.msg_limpiadas, eliminadas), Toast.LENGTH_SHORT).show();
        }
        actualizarEstado();
    }

    /** Actualiza contador de pendientes y mensaje de lista vacía. */
    private void actualizarEstado() {
        int pendientes = 0;
        for (int i = 0; i < listaTareas.getChildCount(); i++) {
            LinearLayout fila = (LinearLayout) listaTareas.getChildAt(i);
            CheckBox check = (CheckBox) fila.getChildAt(0);
            if (!check.isChecked()) pendientes++;
        }
        tvContador.setText(getString(R.string.contador_pendientes, pendientes));
        tvVacio.setVisibility(listaTareas.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }
}