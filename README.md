# Nocta

Gestor de contraseñas simple para Android, centrado en el diseño y las animaciones.
Kotlin + Jetpack Compose + Material 3.

## Qué incluye

- **Configuración inicial** de 4 pasos: bienvenida, contraseña maestra (con medidor de fuerza), apariencia y huella, y confirmación animada.
- **Bóveda**: añadir, editar, borrar (con deshacer), favoritas, búsqueda y copiar usuario/contraseña.
- **Generador** de contraseñas con un toque.
- **Ajustes**: tema (sistema/claro/oscuro), colores dinámicos, huella, borrar todo.
- Bloqueo automático al salir de la app, capturas de pantalla desactivadas y portapapeles que se limpia a los 30 s.

## Seguridad

- Clave derivada de la contraseña maestra con PBKDF2-HMAC-SHA256 (310 000 iteraciones, salt de 16 bytes).
- Bóveda cifrada con AES-256-GCM (nonce de 12 bytes nuevo en cada guardado).
- Huella: la clave de la bóveda se guarda envuelta con una clave de Android Keystore que exige biometría fuerte.
- Sin internet, sin permisos de red, sin nube.

## Animaciones (skill compose-animations)

| Uso | API |
|---|---|
| Cambio de pasos y pantallas | `AnimatedContent` |
| Mostrar/ocultar detalle de una entrada, error | `AnimatedVisibility` |
| Colores, giros y escalas ligadas a un estado | `animate*AsState` |
| Logo, fondo aurora, estado vacío | `rememberInfiniteTransition` |
| Entradas escalonadas, check dibujado, sacudida de error, dado | `Animatable` |
| Reordenado de la lista | `Modifier.animateItem()` |

## Compilar

El workflow `.github/workflows/build.yml` compila sin wrapper (instala Gradle 8.9 en el runner):

1. Sube el contenido de esta carpeta a un repositorio de GitHub.
2. Ve a **Actions → Build APK → Run workflow** (también corre en cada push a `main`).
3. Descarga el artefacto **Nocta-APK** con `Nocta-debug.apk` y `Nocta-release.apk`.

El APK release se firma con la clave de depuración para poder instalarlo directo. Para publicar, cambia `signingConfig` en `app/build.gradle.kts` por tu propia keystore.

Para abrirlo en Android Studio: abre la carpeta y deja que sincronice (o ejecuta `gradle wrapper --gradle-version 8.9` una vez).
