package com.example.listadetareas;

import java.util.HashMap;
import java.util.Map;

/** Datos personales del usuario. Se guardan en Firestore en usuarios/{uid}. */
public class Usuario {

    public static final String CAMPO_NOMBRE = "nombre";
    public static final String CAMPO_EMAIL = "email";
    public static final String CAMPO_CARRERA = "carrera";
    public static final String CAMPO_CREADO = "creadoEn";

    private final String nombre;
    private final String email;
    private final String carrera;

    public Usuario(String nombre, String email, String carrera) {
        this.nombre = nombre == null ? "" : nombre;
        this.email = email == null ? "" : email;
        this.carrera = carrera == null ? "" : carrera;
    }

    public String getNombre() { return nombre; }

    public String getEmail() { return email; }

    public String getCarrera() { return carrera; }

    /** Campos para crear el documento por primera vez (incluye la fecha de alta). */
    public Map<String, Object> toMap() {
        Map<String, Object> datos = new HashMap<>();
        datos.put(CAMPO_NOMBRE, nombre);
        datos.put(CAMPO_EMAIL, email);
        datos.put(CAMPO_CARRERA, carrera);
        datos.put(CAMPO_CREADO, System.currentTimeMillis());
        return datos;
    }
}
