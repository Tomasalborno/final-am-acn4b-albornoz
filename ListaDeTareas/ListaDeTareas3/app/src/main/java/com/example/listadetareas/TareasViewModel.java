package com.example.listadetareas;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * Guarda el estado de la sesión fuera de las vistas, para que no se pierda al
 * navegar entre pantallas o al rotar el dispositivo: la lista de tareas (que
 * se descarga de Firestore una sola vez) y el nombre del usuario.
 */
public class TareasViewModel extends ViewModel {

    public static final int ESTADO_CARGANDO = 0;
    public static final int ESTADO_LISTO = 1;
    public static final int ESTADO_ERROR = 2;

    private final List<Tarea> tareas = new ArrayList<>();
    private final MutableLiveData<Integer> estado = new MutableLiveData<>(ESTADO_CARGANDO);
    private final RepositorioFirestore repositorio = new RepositorioFirestore();

    private boolean inicializado = false;
    private boolean cargaEnCurso = false;
    private boolean errorNotificado = false;
    private String nombre = "";

    public List<Tarea> getTareas() { return tareas; }

    public MutableLiveData<Integer> getEstado() { return estado; }

    public boolean isInicializado() { return inicializado; }

    public boolean isCargaEnCurso() { return cargaEnCurso; }

    public boolean isErrorNotificado() { return errorNotificado; }

    public void setErrorNotificado(boolean errorNotificado) { this.errorNotificado = errorNotificado; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre == null ? "" : nombre; }

    /** Descarga las tareas del usuario desde Firestore. Ignora pedidos repetidos. */
    public void cargarTareas() {
        if (cargaEnCurso) return;
        cargaEnCurso = true;
        errorNotificado = false;
        estado.setValue(ESTADO_CARGANDO);
        repositorio.obtenerTareas(new RepositorioCallback<List<Tarea>>() {
            @Override
            public void onExito(List<Tarea> resultado) {
                tareas.clear();
                tareas.addAll(resultado);
                inicializado = true;
                cargaEnCurso = false;
                estado.setValue(ESTADO_LISTO);
            }

            @Override
            public void onError(Exception error) {
                // Queda sin inicializar: al volver a la pantalla se reintenta.
                inicializado = false;
                cargaEnCurso = false;
                estado.setValue(ESTADO_ERROR);
            }
        });
    }
}
