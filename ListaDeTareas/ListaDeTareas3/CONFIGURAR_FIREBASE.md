# Configurar Firebase (una sola vez)

La app usa **Firebase Authentication** (email y contraseña) y **Cloud Firestore**.
Para que compile y funcione hace falta el archivo `google-services.json` de *tu* proyecto de Firebase.

1. Entrá a <https://console.firebase.google.com> y creá un proyecto (Analytics es opcional).
2. **Agregar app → Android**. Nombre de paquete: `com.example.listadetareas`. Registrá la app.
3. Descargá `google-services.json` y copialo en la carpeta `app/` (al lado de `app/build.gradle.kts`).
4. **Build → Authentication → Comenzar → Método de acceso → Correo electrónico/contraseña → Habilitar.**
5. **Build → Firestore Database → Crear base de datos** (modo producción, cualquier región).
6. En la pestaña **Reglas** de Firestore pegá el contenido de `firestore.rules` y publicá.
7. En Android Studio: *File → Sync Project with Gradle Files* y ejecutá la app.

## Estructura de datos

```
usuarios/{uid}                    nombre, email, carrera, creadoEn
usuarios/{uid}/tareas/{tareaId}   texto, icono, creadaEn, completada
```

## Notas

- `google-services.json` **se sube al repositorio**: así quien corrija el trabajo puede compilarlo sin configurar nada.
  No contiene secretos: la seguridad la dan las reglas de Firestore.
- Si querés probar sin email real, registrá cualquier dirección con formato válido (por ejemplo `prueba@test.com`);
  la verificación de email es opcional y no bloquea el ingreso.
