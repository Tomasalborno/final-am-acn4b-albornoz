package com.example.listadetareas;

import java.util.regex.Pattern;

/** Validaciones de los formularios de acceso y de perfil. No depende de Android. */
public final class Validador {

    /** Firebase exige como mínimo 6 caracteres en la contraseña. */
    public static final int MIN_PASSWORD = 6;
    public static final int MIN_NOMBRE = 2;

    private static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$");

    private Validador() { }

    public static boolean emailValido(String email) {
        return email != null && EMAIL.matcher(email.trim()).matches();
    }

    public static boolean passwordValida(String password) {
        return password != null && password.length() >= MIN_PASSWORD;
    }

    public static boolean nombreValido(String nombre) {
        return nombre != null && nombre.trim().length() >= MIN_NOMBRE;
    }

    /** Nombre provisorio a partir del email ("ana.perez@x.com" -> "ana.perez"). */
    public static String nombreDesdeEmail(String email) {
        if (email == null || email.isEmpty()) return "";
        int arroba = email.indexOf('@');
        return arroba > 0 ? email.substring(0, arroba) : email;
    }
}
