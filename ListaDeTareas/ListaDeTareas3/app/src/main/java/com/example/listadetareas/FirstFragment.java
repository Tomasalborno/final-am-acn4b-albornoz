package com.example.listadetareas;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal: lista dinámica de tareas del usuario. Cada cambio
 * (agregar, tildar, eliminar, limpiar) se guarda en Cloud Firestore.
 */
public class FirstFragment extends Fragment {

    private LinearLayout listaTareas;
    private EditText etNuevaTarea;
    private TextView tvContador, tvVacio, tvSaludo;
    private ProgressBar progressTareas;
    private Button btnAgregar;
    private TareasViewModel viewModel;
    private RepositorioFirestore repositorio;
    private Context appContext;

    // Para operaciones que se guardan "en segundo plano": sólo interesa avisar si fallan.
    private final RepositorioCallback<Void> avisarSiFalla = new RepositorioCallback<Void>() {
        @Override
        public void onExito(Void resultado) { }

        @Override
        public void onError(Exception error) {
            if (appContext != null) {
                Toast.makeText(appContext, R.string.msg_error_sync, Toast.LENGTH_LONG).show();
            }
        }
    };

    // Recibe el resultado de la pantalla de detalle (Activity -> Fragment).
    private final ActivityResultLauncher<Intent> detalleLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data == null || viewModel == null) return;
                int pos = data.getIntExtra(DetalleTareaActivity.EXTRA_POSICION, -1);
                boolean completada = data.getBooleanExtra(DetalleTareaActivity.EXTRA_COMPLETADA, false);
                List<Tarea> tareas = viewModel.getTareas();
                if (pos >= 0 && pos < tareas.size()) {
                    Tarea tarea = tareas.get(pos);
                    if (tarea.isCompletada() != completada) {
                        tarea.setCompletada(completada);
                        repositorio.actualizarCompletada(tarea.getId(), completada, avisarSiFalla);
                    }
                    if (getView() != null) renderLista();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_first, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TareasViewModel.class);
        repositorio = new RepositorioFirestore();
        appContext = requireContext().getApplicationContext();

        listaTareas = view.findViewById(R.id.listaTareas);
        etNuevaTarea = view.findViewById(R.id.etNuevaTarea);
        tvContador = view.findViewById(R.id.tvContador);
        tvVacio = view.findViewById(R.id.tvVacio);
        tvSaludo = view.findViewById(R.id.tvSaludo);
        progressTareas = view.findViewById(R.id.progressTareas);
        btnAgregar = view.findViewById(R.id.btnAgregar);
        Button btnLimpiar = view.findViewById(R.id.btnLimpiar);
        Button btnMotivacion = view.findViewById(R.id.btnMotivacion);
        ImageButton btnPerfil = view.findViewById(R.id.btnPerfil);

        tvSaludo.setText(getString(R.string.saludo, viewModel.getNombre()));

        btnAgregar.setOnClickListener(v -> agregarDesdeInput());

        etNuevaTarea.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                agregarDesdeInput();
                return true;
            }
            return false;
        });

        btnLimpiar.setOnClickListener(v -> limpiarCompletadas());

        // Navegación hacia las otras pantallas (Navigation Component).
        btnMotivacion.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_SecondFragment));
        btnPerfil.setOnClickListener(v ->
                NavHostFragment.findNavController(FirstFragment.this)
                        .navigate(R.id.action_FirstFragment_to_PerfilFragment));

        // Las tareas se descargan de Firestore una sola vez y quedan en el ViewModel.
        viewModel.getEstado().observe(getViewLifecycleOwner(), estado -> {
            boolean cargando = estado == TareasViewModel.ESTADO_CARGANDO;
            progressTareas.setVisibility(cargando ? View.VISIBLE : View.GONE);
            // Mientras se descargan las tareas no se puede agregar: la descarga reemplaza la lista.
            btnAgregar.setEnabled(!cargando);
            etNuevaTarea.setEnabled(!cargando);
            renderLista();
            if (estado == TareasViewModel.ESTADO_ERROR && !viewModel.isErrorNotificado()) {
                viewModel.setErrorNotificado(true);
                Toast.makeText(appContext, R.string.msg_error_carga, Toast.LENGTH_LONG).show();
            }
        });
        if (!viewModel.isInicializado() && !viewModel.isCargaEnCurso()) {
            viewModel.cargarTareas();
        }
    }

    private void renderLista() {
        listaTareas.removeAllViews();
        for (Tarea t : viewModel.getTareas()) {
            listaTareas.addView(crearFila(t));
        }
        actualizarEstado();
    }

    private void agregarDesdeInput() {
        String texto = etNuevaTarea.getText().toString().trim();
        if (texto.isEmpty()) {
            etNuevaTarea.setError(getString(R.string.error_vacio));
            return;
        }
        Tarea nueva = new Tarea(texto, Tarea.ICONO_DEFAULT);
        nueva.setId(repositorio.nuevoIdTarea());
        viewModel.getTareas().add(nueva);
        listaTareas.addView(crearFila(nueva));
        repositorio.guardarTarea(nueva, avisarSiFalla);
        etNuevaTarea.setText("");
        actualizarEstado();
        Toast.makeText(requireContext(), R.string.msg_agregada, Toast.LENGTH_SHORT).show();
    }

    private View crearFila(Tarea tarea) {
        Context ctx = requireContext();
        int pad = getResources().getDimensionPixelSize(R.dimen.task_padding);
        int margen = getResources().getDimensionPixelSize(R.dimen.task_margin);
        int iconSize = getResources().getDimensionPixelSize(R.dimen.delete_icon_size);
        int iconTarea = getResources().getDimensionPixelSize(R.dimen.task_icon_size);

        LinearLayout fila = new LinearLayout(ctx);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setBackgroundResource(R.drawable.bg_task_item);
        fila.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFila.bottomMargin = margen;
        fila.setLayoutParams(lpFila);

        CheckBox check = new CheckBox(ctx);

        ImageView ivIcono = new ImageView(ctx);
        ivIcono.setImageResource(tarea.getIconoRes());
        ivIcono.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(iconTarea, iconTarea);
        lpIcono.setMarginEnd(getResources().getDimensionPixelSize(R.dimen.element_spacing));
        ivIcono.setLayoutParams(lpIcono);

        TextView tvTarea = new TextView(ctx);
        tvTarea.setText(tarea.getTexto());
        tvTarea.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.task_text_size));
        tvTarea.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        aplicarEstilo(tvTarea, tarea.isCompletada());

        ImageButton btnBorrar = new ImageButton(ctx);
        btnBorrar.setImageResource(R.drawable.ic_delete);
        btnBorrar.setBackground(null);
        btnBorrar.setContentDescription(getString(R.string.cd_eliminar));
        btnBorrar.setLayoutParams(new LinearLayout.LayoutParams(iconSize, iconSize));

        check.setChecked(tarea.isCompletada());
        check.setOnCheckedChangeListener((buttonView, marcado) -> {
            tarea.setCompletada(marcado);
            aplicarEstilo(tvTarea, marcado);
            repositorio.actualizarCompletada(tarea.getId(), marcado, avisarSiFalla);
            actualizarEstado();
        });

        // Tocar el texto abre el detalle y envía los datos por extras.
        tvTarea.setOnClickListener(v -> abrirDetalle(tarea));

        btnBorrar.setOnClickListener(v -> {
            viewModel.getTareas().remove(tarea);
            listaTareas.removeView(fila);
            repositorio.eliminarTarea(tarea.getId(), avisarSiFalla);
            actualizarEstado();
            Toast.makeText(ctx, R.string.msg_eliminada, Toast.LENGTH_SHORT).show();
        });

        fila.addView(check);
        fila.addView(ivIcono);
        fila.addView(tvTarea);
        fila.addView(btnBorrar);
        return fila;
    }

    private void aplicarEstilo(TextView tv, boolean completada) {
        if (completada) {
            tv.setPaintFlags(tv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tv.setTextColor(getResources().getColor(R.color.text_done, requireContext().getTheme()));
        } else {
            tv.setPaintFlags(tv.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            tv.setTextColor(getResources().getColor(R.color.text_primary, requireContext().getTheme()));
        }
    }

    private void abrirDetalle(Tarea tarea) {
        Intent intent = new Intent(requireContext(), DetalleTareaActivity.class);
        intent.putExtra(DetalleTareaActivity.EXTRA_TEXTO, tarea.getTexto());
        intent.putExtra(DetalleTareaActivity.EXTRA_ICONO, tarea.getIconoRes());
        intent.putExtra(DetalleTareaActivity.EXTRA_CREADA, tarea.getCreadaEn());
        intent.putExtra(DetalleTareaActivity.EXTRA_COMPLETADA, tarea.isCompletada());
        intent.putExtra(DetalleTareaActivity.EXTRA_POSICION, viewModel.getTareas().indexOf(tarea));
        detalleLauncher.launch(intent);
    }

    private void limpiarCompletadas() {
        List<String> idsCompletadas = new ArrayList<>();
        for (Tarea t : viewModel.getTareas()) {
            if (t.isCompletada()) idsCompletadas.add(t.getId());
        }
        int eliminadas = idsCompletadas.size();
        if (eliminadas == 0) {
            Toast.makeText(requireContext(), R.string.msg_nada_limpiar, Toast.LENGTH_SHORT).show();
            return;
        }
        viewModel.getTareas().removeIf(Tarea::isCompletada);
        repositorio.eliminarTareas(idsCompletadas, avisarSiFalla);
        Toast.makeText(requireContext(),
                getResources().getQuantityString(R.plurals.msg_limpiadas, eliminadas, eliminadas),
                Toast.LENGTH_SHORT).show();
        renderLista();
    }

    private void actualizarEstado() {
        int pendientes = 0;
        for (Tarea t : viewModel.getTareas()) {
            if (!t.isCompletada()) pendientes++;
        }
        tvContador.setText(getResources().getQuantityString(
                R.plurals.contador_pendientes, pendientes, pendientes));
        Integer estado = viewModel.getEstado().getValue();
        boolean cargando = estado != null && estado == TareasViewModel.ESTADO_CARGANDO;
        tvVacio.setVisibility(!cargando && viewModel.getTareas().isEmpty() ? View.VISIBLE : View.GONE);
    }
}
