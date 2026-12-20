package com.example.listadetareas;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de registro: crea la cuenta en Firebase Authentication, guarda el
 * documento del usuario con sus tareas de ejemplo en Firestore y envía el
 * email de verificación (que es opcional: no bloquea el ingreso).
 */
public class RegistroActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private RepositorioFirestore repositorio;

    private EditText etNombre, etEmail, etPassword, etConfirmar;
    private Button btnCrearCuenta;
    private TextView tvIrLogin;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);

        auth = FirebaseAuth.getInstance();
        repositorio = new RepositorioFirestore();

        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmar = findViewById(R.id.etConfirmar);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        tvIrLogin = findViewById(R.id.tvIrLogin);
        progress = findViewById(R.id.progressRegistro);

        // Dato recibido desde el login (extras del Intent).
        String emailRecibido = getIntent().getStringExtra(LoginActivity.EXTRA_EMAIL);
        if (emailRecibido != null && savedInstanceState == null) {
            etEmail.setText(emailRecibido);
        }

        btnCrearCuenta.setOnClickListener(v -> intentarRegistro());

        etConfirmar.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarRegistro();
                return true;
            }
            return false;
        });

        tvIrLogin.setOnClickListener(v -> finish());
    }

    private void intentarRegistro() {
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmar = etConfirmar.getText().toString();

        if (!Validador.nombreValido(nombre)) {
            etNombre.setError(getString(R.string.error_nombre));
            etNombre.requestFocus();
            return;
        }
        if (!Validador.emailValido(email)) {
            etEmail.setError(getString(R.string.error_email));
            etEmail.requestFocus();
            return;
        }
        if (!Validador.passwordValida(password)) {
            etPassword.setError(getString(R.string.error_password));
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(confirmar)) {
            etConfirmar.setError(getString(R.string.error_password_distinta));
            etConfirmar.requestFocus();
            return;
        }

        setCargando(true);
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            FirebaseUser usuario = auth.getCurrentUser();
            if (task.isSuccessful() && usuario != null) {
                alCrearseLaCuenta(usuario, nombre, email);
            } else {
                setCargando(false);
                Toast.makeText(this, ErroresAuth.mensaje(this, task.getException()),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void alCrearseLaCuenta(FirebaseUser usuario, String nombre, String email) {
        // Verificación de email: es opcional, por eso no se espera su resultado para entrar.
        usuario.sendEmailVerification().addOnCompleteListener(tarea -> {
            if (tarea.isSuccessful()) {
                Toast.makeText(getApplicationContext(), R.string.msg_verificacion_enviada,
                        Toast.LENGTH_LONG).show();
            }
        });

        repositorio.crearPerfilConTareas(new Usuario(nombre, email, ""), tareasDeEjemplo(),
                new RepositorioCallback<Void>() {
                    @Override
                    public void onExito(Void resultado) {
                        Toast.makeText(getApplicationContext(), R.string.msg_cuenta_creada,
                                Toast.LENGTH_SHORT).show();
                        abrirPrincipal(nombre, email);
                    }

                    @Override
                    public void onError(Exception error) {
                        // La cuenta ya existe: se entra igual y el perfil se puede completar después.
                        Toast.makeText(getApplicationContext(), R.string.msg_error_perfil_creacion,
                                Toast.LENGTH_LONG).show();
                        abrirPrincipal(nombre, email);
                    }
                });
    }

    /** Las cuatro tareas con las que arranca cada usuario nuevo. */
    private List<Tarea> tareasDeEjemplo() {
        List<Tarea> ejemplos = new ArrayList<>();
        ejemplos.add(new Tarea(getString(R.string.tarea_1), Tarea.ICONO_INFORME));
        ejemplos.add(new Tarea(getString(R.string.tarea_2), Tarea.ICONO_COMPRAS));
        ejemplos.add(new Tarea(getString(R.string.tarea_3), Tarea.ICONO_ESTUDIO));
        ejemplos.add(new Tarea(getString(R.string.tarea_4), Tarea.ICONO_REUNION));
        return ejemplos;
    }

    private void abrirPrincipal(String nombre, String email) {
        if (isFinishing() || isDestroyed()) return;
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_NOMBRE, nombre);
        intent.putExtra(MainActivity.EXTRA_EMAIL, email);
        // Se limpia la pila para que "atrás" no vuelva al registro ni al login.
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnCrearCuenta.setEnabled(!cargando);
        tvIrLogin.setEnabled(!cargando);
    }
}
