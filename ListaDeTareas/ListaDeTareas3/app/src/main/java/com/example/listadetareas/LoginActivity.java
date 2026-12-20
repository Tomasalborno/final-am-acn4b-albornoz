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

/**
 * Pantalla de inicio de sesión (Firebase Authentication con email y contraseña).
 * Si ya hay una sesión guardada, entra directo a la app.
 */
public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "extra_email";

    private FirebaseAuth auth;
    private RepositorioFirestore repositorio;

    private EditText etEmail, etPassword;
    private Button btnIngresar;
    private TextView tvOlvide, tvIrRegistro;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        repositorio = new RepositorioFirestore();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        tvOlvide = findViewById(R.id.tvOlvide);
        tvIrRegistro = findViewById(R.id.tvIrRegistro);
        progress = findViewById(R.id.progressLogin);

        btnIngresar.setOnClickListener(v -> intentarLogin());

        etPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentarLogin();
                return true;
            }
            return false;
        });

        tvOlvide.setOnClickListener(v -> recuperarPassword());

        // Se envía el email que ya escribió para que no tenga que repetirlo.
        tvIrRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroActivity.class);
            intent.putExtra(EXTRA_EMAIL, etEmail.getText().toString().trim());
            startActivity(intent);
        });

        // Sesión guardada de una vez anterior: no hace falta volver a ingresar.
        FirebaseUser actual = auth.getCurrentUser();
        if (actual != null) {
            entrarALaApp(actual);
        }
    }

    private void intentarLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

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

        setCargando(true);
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (isFinishing() || isDestroyed()) return;
            FirebaseUser usuario = auth.getCurrentUser();
            if (task.isSuccessful() && usuario != null) {
                int mensaje = usuario.isEmailVerified()
                        ? R.string.msg_bienvenido : R.string.msg_email_no_verificado;
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
                entrarALaApp(usuario);
            } else {
                setCargando(false);
                Toast.makeText(this, ErroresAuth.mensaje(this, task.getException()),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void recuperarPassword() {
        String email = etEmail.getText().toString().trim();
        if (!Validador.emailValido(email)) {
            etEmail.setError(getString(R.string.error_email_recuperar));
            etEmail.requestFocus();
            return;
        }
        auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
            int mensaje = task.isSuccessful() ? R.string.msg_reset_enviado : R.string.msg_reset_error;
            Toast.makeText(getApplicationContext(), mensaje, Toast.LENGTH_LONG).show();
        });
    }

    /**
     * Trae el documento del usuario desde Firestore (para saludarlo por su
     * nombre) y abre la pantalla principal pasándole los datos por extras.
     */
    private void entrarALaApp(FirebaseUser usuario) {
        setCargando(true);
        String email = usuario.getEmail() == null ? "" : usuario.getEmail();
        repositorio.obtenerPerfil(new RepositorioCallback<Usuario>() {
            @Override
            public void onExito(Usuario perfil) {
                String nombre = perfil != null ? perfil.getNombre() : "";
                if (nombre.isEmpty()) nombre = Validador.nombreDesdeEmail(email);
                abrirPrincipal(nombre, email);
            }

            @Override
            public void onError(Exception error) {
                // Sin conexión o sin permisos: se entra igual, con un nombre provisorio.
                Toast.makeText(getApplicationContext(), R.string.msg_perfil_no_cargado,
                        Toast.LENGTH_LONG).show();
                abrirPrincipal(Validador.nombreDesdeEmail(email), email);
            }
        });
    }

    private void abrirPrincipal(String nombre, String email) {
        if (isFinishing() || isDestroyed()) return;
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_NOMBRE, nombre);
        intent.putExtra(MainActivity.EXTRA_EMAIL, email);
        startActivity(intent);
        finish();
    }

    private void setCargando(boolean cargando) {
        progress.setVisibility(cargando ? View.VISIBLE : View.GONE);
        btnIngresar.setEnabled(!cargando);
        tvOlvide.setEnabled(!cargando);
        tvIrRegistro.setEnabled(!cargando);
    }
}
