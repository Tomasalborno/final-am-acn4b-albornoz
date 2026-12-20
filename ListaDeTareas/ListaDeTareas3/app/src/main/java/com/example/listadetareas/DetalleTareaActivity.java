package com.example.listadetareas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Pantalla de detalle de una tarea. Recibe los datos por extras del Intent. */
public class DetalleTareaActivity extends AppCompatActivity {

    public static final String EXTRA_TEXTO = "extra_texto";
    public static final String EXTRA_ICONO = "extra_icono";
    public static final String EXTRA_CREADA = "extra_creada";
    public static final String EXTRA_COMPLETADA = "extra_completada";
    public static final String EXTRA_POSICION = "extra_posicion";

    private boolean completada;
    private int posicion;
    private TextView tvEstado;
    private Button btnToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_tarea);

        Intent intent = getIntent();
        String texto = intent.getStringExtra(EXTRA_TEXTO);
        int icono = intent.getIntExtra(EXTRA_ICONO, R.drawable.ic_task_default);
        long creada = intent.getLongExtra(EXTRA_CREADA, System.currentTimeMillis());
        posicion = intent.getIntExtra(EXTRA_POSICION, -1);
        if (savedInstanceState == null) {
            completada = intent.getBooleanExtra(EXTRA_COMPLETADA, false);
        } else {
            completada = savedInstanceState.getBoolean(EXTRA_COMPLETADA);
        }

        ImageView ivIcono = findViewById(R.id.ivDetalleIcono);
        TextView tvTitulo = findViewById(R.id.tvDetalleTitulo);
        TextView tvFecha = findViewById(R.id.tvDetalleFecha);
        tvEstado = findViewById(R.id.tvDetalleEstado);
        btnToggle = findViewById(R.id.btnToggleEstado);
        Button btnVolver = findViewById(R.id.btnVolver);

        ivIcono.setImageResource(icono);
        tvTitulo.setText(texto);
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date(creada));
        tvFecha.setText(getString(R.string.detalle_creada, fecha));

        btnToggle.setOnClickListener(v -> {
            completada = !completada;
            actualizarEstado();
        });
        btnVolver.setOnClickListener(v -> finish());

        actualizarEstado();
    }

    private void actualizarEstado() {
        tvEstado.setText(completada ? R.string.detalle_estado_completada : R.string.detalle_estado_pendiente);
        btnToggle.setText(completada ? R.string.btn_marcar_pendiente : R.string.btn_marcar_completada);

        // Se devuelve el resultado en cada cambio, así también funciona con el botón "atrás".
        Intent resultado = new Intent();
        resultado.putExtra(EXTRA_POSICION, posicion);
        resultado.putExtra(EXTRA_COMPLETADA, completada);
        setResult(RESULT_OK, resultado);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(EXTRA_COMPLETADA, completada);
    }
}
