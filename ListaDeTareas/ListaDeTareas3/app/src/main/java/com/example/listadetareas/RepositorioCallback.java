package com.example.listadetareas;

/** Respuesta de una operación asincrónica con Firebase. */
public interface RepositorioCallback<T> {

    void onExito(T resultado);

    void onError(Exception error);
}
