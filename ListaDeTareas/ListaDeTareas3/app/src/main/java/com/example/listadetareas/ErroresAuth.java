package com.example.listadetareas;

import android.content.Context;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/** Traduce los errores de Firebase Auth a mensajes claros para el usuario. */
public final class ErroresAuth {

    private ErroresAuth() { }

    public static String mensaje(Context context, Exception error) {
        int res;
        if (error instanceof FirebaseAuthInvalidCredentialsException
                || error instanceof FirebaseAuthInvalidUserException) {
            res = R.string.err_credenciales;
        } else if (error instanceof FirebaseAuthUserCollisionException) {
            res = R.string.err_email_en_uso;
        } else if (error instanceof FirebaseAuthWeakPasswordException) {
            res = R.string.err_password_debil;
        } else if (error instanceof FirebaseNetworkException) {
            res = R.string.err_sin_conexion;
        } else {
            res = R.string.err_auth_generico;
        }
        return context.getString(res);
    }
}
