package com.example.listadetareas;

import androidx.annotation.Nullable;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Único lugar de la app que habla con Cloud Firestore.
 *
 * Estructura de la base:
 *   usuarios/{uid}                  -> documento con los datos personales
 *   usuarios/{uid}/tareas/{tareaId} -> collection con las tareas del usuario
 *
 * Todas las operaciones usan el usuario que tiene la sesión iniciada, así
 * cada persona sólo lee y escribe sus propios datos.
 */
public class RepositorioFirestore {

    public static final String COL_USUARIOS = "usuarios";
    public static final String COL_TAREAS = "tareas";

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final FirebaseAuth auth = FirebaseAuth.getInstance();

    /** Uid del usuario con sesión iniciada, o null si no hay ninguna. */
    @Nullable
    public String uidActual() {
        FirebaseUser usuario = auth.getCurrentUser();
        return usuario == null ? null : usuario.getUid();
    }

    private DocumentReference docUsuario(String uid) {
        return db.collection(COL_USUARIOS).document(uid);
    }

    private CollectionReference colTareas(String uid) {
        return docUsuario(uid).collection(COL_TAREAS);
    }

    private Exception sinSesion() {
        return new IllegalStateException("No hay una sesión iniciada");
    }

    // ------------------------------------------------------------------
    // Usuario (documento)
    // ------------------------------------------------------------------

    /**
     * Crea el documento del usuario y sus tareas de ejemplo en una sola
     * operación (batch): o se guarda todo o no se guarda nada.
     */
    public void crearPerfilConTareas(Usuario usuario, List<Tarea> tareasEjemplo,
                                     RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        WriteBatch batch = db.batch();
        batch.set(docUsuario(uid), usuario.toMap());
        CollectionReference coleccion = colTareas(uid);
        for (Tarea tarea : tareasEjemplo) {
            DocumentReference ref = coleccion.document();
            tarea.setId(ref.getId());
            batch.set(ref, tarea.toMap());
        }
        batch.commit()
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }

    /** Trae el documento del usuario. Devuelve null si todavía no existe. */
    public void obtenerPerfil(RepositorioCallback<Usuario> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        docUsuario(uid).get()
                .addOnSuccessListener(doc -> callback.onExito(aUsuario(doc)))
                .addOnFailureListener(callback::onError);
    }

    /** Actualiza nombre y carrera. Si el documento no existe, lo crea. */
    public void actualizarPerfil(String nombre, String carrera,
                                 RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        Map<String, Object> cambios = new HashMap<>();
        cambios.put(Usuario.CAMPO_NOMBRE, nombre);
        cambios.put(Usuario.CAMPO_CARRERA, carrera);
        docUsuario(uid).set(cambios, SetOptions.merge())
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }

    @Nullable
    private Usuario aUsuario(DocumentSnapshot doc) {
        if (!doc.exists()) return null;
        return new Usuario(
                doc.getString(Usuario.CAMPO_NOMBRE),
                doc.getString(Usuario.CAMPO_EMAIL),
                doc.getString(Usuario.CAMPO_CARRERA));
    }

    // ------------------------------------------------------------------
    // Tareas (collection)
    // ------------------------------------------------------------------

    /** Trae todas las tareas del usuario, de la más vieja a la más nueva. */
    public void obtenerTareas(RepositorioCallback<List<Tarea>> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        colTareas(uid).orderBy(Tarea.CAMPO_CREADA, Query.Direction.ASCENDING).get()
                .addOnSuccessListener(resultado -> {
                    List<Tarea> tareas = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : resultado) {
                        Long creada = doc.getLong(Tarea.CAMPO_CREADA);
                        Boolean completada = doc.getBoolean(Tarea.CAMPO_COMPLETADA);
                        tareas.add(new Tarea(
                                doc.getId(),
                                doc.getString(Tarea.CAMPO_TEXTO),
                                doc.getString(Tarea.CAMPO_ICONO),
                                creada == null ? 0L : creada,
                                completada != null && completada));
                    }
                    callback.onExito(tareas);
                })
                .addOnFailureListener(callback::onError);
    }

    /** Genera el id de una tarea nueva sin esperar a la red. */
    public String nuevoIdTarea() {
        String uid = uidActual();
        return uid == null ? UUID.randomUUID().toString() : colTareas(uid).document().getId();
    }

    /** Guarda (o reemplaza) una tarea. La tarea tiene que tener id. */
    public void guardarTarea(Tarea tarea, RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        colTareas(uid).document(tarea.getId()).set(tarea.toMap())
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }

    public void actualizarCompletada(String tareaId, boolean completada,
                                     RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        colTareas(uid).document(tareaId).update(Tarea.CAMPO_COMPLETADA, completada)
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }

    public void eliminarTarea(String tareaId, RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        colTareas(uid).document(tareaId).delete()
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }

    /** Elimina varias tareas de una sola vez. */
    public void eliminarTareas(List<String> ids, RepositorioCallback<Void> callback) {
        String uid = uidActual();
        if (uid == null) {
            callback.onError(sinSesion());
            return;
        }
        WriteBatch batch = db.batch();
        for (String id : ids) {
            batch.delete(colTareas(uid).document(id));
        }
        batch.commit()
                .addOnSuccessListener(v -> callback.onExito(null))
                .addOnFailureListener(callback::onError);
    }
}
