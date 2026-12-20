package com.example.listadetareas;

import java.util.HashMap;
import java.util.Map;

/**
 * Modelo de una tarea. Se guarda en Firestore en la ruta
 * usuarios/{uid}/tareas/{id}.
 *
 * El ícono se guarda como una clave de texto (y no como el id del recurso),
 * porque los ids de R.drawable cambian entre compilaciones.
 */
public class Tarea {

    public static final String ICONO_INFORME = "informe";
    public static final String ICONO_COMPRAS = "compras";
    public static final String ICONO_ESTUDIO = "estudio";
    public static final String ICONO_REUNION = "reunion";
    public static final String ICONO_DEFAULT = "default";

    public static final String CAMPO_TEXTO = "texto";
    public static final String CAMPO_ICONO = "icono";
    public static final String CAMPO_CREADA = "creadaEn";
    public static final String CAMPO_COMPLETADA = "completada";

    private String id;
    private final String texto;
    private final String icono;
    private final long creadaEn;
    private boolean completada;

    /** Tarea nueva: se crea ahora y empieza pendiente. */
    public Tarea(String texto, String icono) {
        this(null, texto, icono, System.currentTimeMillis(), false);
    }

    /** Tarea ya existente (por ejemplo, leída desde Firestore). */
    public Tarea(String id, String texto, String icono, long creadaEn, boolean completada) {
        this.id = id;
        this.texto = texto;
        this.icono = icono == null ? ICONO_DEFAULT : icono;
        this.creadaEn = creadaEn;
        this.completada = completada;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getTexto() { return texto; }

    public String getIcono() { return icono; }

    public long getCreadaEn() { return creadaEn; }

    public boolean isCompletada() { return completada; }

    public void setCompletada(boolean completada) { this.completada = completada; }

    /** Recurso gráfico que corresponde a la clave de ícono guardada. */
    public int getIconoRes() {
        switch (icono) {
            case ICONO_INFORME:
                return R.drawable.ic_task_informe;
            case ICONO_COMPRAS:
                return R.drawable.ic_task_compras;
            case ICONO_ESTUDIO:
                return R.drawable.ic_task_estudio;
            case ICONO_REUNION:
                return R.drawable.ic_task_reunion;
            default:
                return R.drawable.ic_task_default;
        }
    }

    /** Campos tal como se guardan en el documento de Firestore. */
    public Map<String, Object> toMap() {
        Map<String, Object> datos = new HashMap<>();
        datos.put(CAMPO_TEXTO, texto);
        datos.put(CAMPO_ICONO, icono);
        datos.put(CAMPO_CREADA, creadaEn);
        datos.put(CAMPO_COMPLETADA, completada);
        return datos;
    }
}
