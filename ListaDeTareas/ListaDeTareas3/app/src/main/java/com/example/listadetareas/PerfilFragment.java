package com.example.listadetareas;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Perfil del usuario: muestra y permite editar sus datos personales, que se
 * guardan en el documento usuarios/{uid} de Firestore. También muestra el
 * estado de verificación del email y permite cerrar sesión.
 */
public class PerfilFragment extends Fragment {

    private TareasViewModel viewModel;
    private RepositorioFirestore repositorio;
    private Context appContext;

    private EditText etNombre, etCarrera;
    private TextView tvEmail, tvVerificacion, tvEstadisticas;
    private Button btnGuardar, btnReenviar, btnCerrarSesion;
    private ProgressBar progress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TareasViewModel.class);
        repositorio = new RepositorioFirestore();
        appContext = requireContext().getApplicationContext();

        etNombre = view.findViewById(R.id.etPerfilNombre);
        etCarrera = view.findViewById(R.id.etPerfilCarrera);
        tvEmail = view.findViewById(R.id.tvPerfilEmail);
        tvVerificacion = view.findViewById(R.id.tvPerfilVerificacion);
        tvEstadisticas = view.findViewById(R.id.tvPerfilEstadisticas);
        btnGuardar = view.findViewById(R.id.btnGuardarPerfil);
        btnReenviar = view.findViewById(R.id.btnReenviarVerificacion);
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion);
        progress = view.findViewById(R.id.progressPerfil);

        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario != null) {
            tvEmail.setText(usuario.getEmail());
        }
        etNombre.setText(viewModel.getNombre());

        actualizarVerificacion();
        actualizarEstadisticas();
        cargarPerfil();

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnReenviar.setOnClickListener(v -> reenviarVerificacion());
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
    }

    @Override
    public void onResume() {
        super.onResume();
        // Si el usuario verificó su email desde el correo, se refleja al volver a la app.
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario != null) {
            usuario.reload().addOnCompleteListener(task -> {
                if (getView() != null) actualizarVerificacion();
            });
        }
    }

    private void cargarPerfil() {
        progress.setVisibility(View.VISIBLE);
        repositorio.obtenerPerfil(new RepositorioCallback<Usuario>() {
            @Override
            public void onExito(Usuario perfil) {
                if (getView() == null) return;
                progress.setVisibility(View.GONE);
                if (perfil != null) {
                    etNombre.setText(perfil.getNombre());
                    etCarrera.setText(perfil.getCarrera());
                }
            }

            @Override
            public void onError(Exception error) {
                Toast.makeText(appContext, R.string.msg_perfil_no_cargado, Toast.LENGTH_LONG).show();
                if (getView() == null) return;
                progress.setVisibility(View.GONE);
            }
        });
    }

    private void guardarCambios() {
        String nombre = etNombre.getText().toString().trim();
        String carrera = etCarrera.getText().toString().trim();
        if (!Validador.nombreValido(nombre)) {
            etNombre.setError(getString(R.string.error_nombre));
            etNombre.requestFocus();
            return;
        }

        btnGuardar.setEnabled(false);
        repositorio.actualizarPerfil(nombre, carrera, new RepositorioCallback<Void>() {
            @Override
            public void onExito(Void resultado) {
                viewModel.setNombre(nombre);
                Toast.makeText(appContext, R.string.msg_perfil_guardado, Toast.LENGTH_SHORT).show();
                if (getView() != null) btnGuardar.setEnabled(true);
            }

            @Override
            public void onError(Exception error) {
                Toast.makeText(appContext, R.string.msg_error_guardar_perfil, Toast.LENGTH_LONG).show();
                if (getView() != null) btnGuardar.setEnabled(true);
            }
        });
    }

    private void reenviarVerificacion() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) return;
        usuario.sendEmailVerification().addOnCompleteListener(task -> {
            int mensaje = task.isSuccessful()
                    ? R.string.msg_verificacion_enviada : R.string.msg_error_verificacion;
            Toast.makeText(appContext, mensaje, Toast.LENGTH_LONG).show();
        });
    }

    private void cerrarSesion() {
        FirebaseAuth.getInstance().signOut();
        Toast.makeText(appContext, R.string.msg_sesion_cerrada, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void actualizarVerificacion() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        boolean verificado = usuario != null && usuario.isEmailVerified();
        tvVerificacion.setText(verificado ? R.string.perfil_verificado : R.string.perfil_no_verificado);
        tvVerificacion.setTextColor(ContextCompat.getColor(requireContext(),
                verificado ? R.color.success : R.color.text_secondary));
        btnReenviar.setVisibility(verificado ? View.GONE : View.VISIBLE);
    }

    private void actualizarEstadisticas() {
        int total = viewModel.getTareas().size();
        int completadas = 0;
        for (Tarea t : viewModel.getTareas()) {
            if (t.isCompletada()) completadas++;
        }
        tvEstadisticas.setText(getString(R.string.perfil_estadisticas, total, completadas));
    }
}
