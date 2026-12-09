# Recipes4Android

Cliente Android de solo consulta para [Tandoor Recipes](https://github.com/TandoorRecipes/recipes). Es un fork independiente y recortado de [kitshn](https://github.com/kitshn-app/kitshn) 2.1.6 (commit `e971bb1`), de aimok04 y colaboradores, distribuido bajo GPL-3.0.

## Qué hace

- Inicio con filtros rápidos por palabra clave (las más repetidas entre tus recetas), una receta sugerida al azar y la lista de recetas. Sin imágenes: cada receta se identifica con su inicial sobre una forma de Material 3 Expressive, con los colores dinámicos del sistema (Material You) y la tipografía del sistema. La forma y el color dependen del id de la receta, así que no cambian entre sesiones.

- Orden de la lista configurable desde el icono de la barra de búsqueda.

- Buscador de recetas con los filtros de Tandoor (palabras clave, ingredientes, valoración, orden).

- Ficha de receta con escalado de raciones, lista completa de ingredientes antes de los pasos, temporizadores y modo cocina paso a paso. No se descargan imágenes ni vídeos.

- Modo cocina: se abre en el primer paso; deslizando hacia la derecha (desde el centro de la pantalla, no desde el borde, que es el gesto de atrás) aparece la página de ingredientes, también accesible desde el primer elemento del indicador inferior. Las casillas de ingredientes se comparten entre esa página y los pasos.

- "Enviar a la compra": abre el menú Compartir con un mensaje para el bot de la lista de la compra, `+ 300 g espaguetis, 2 huevos, ajo`. Ajusta las cantidades a las raciones elegidas, omite encabezados, ingredientes marcados (lo que ya hay en casa) y alimentos con "ignorar en la lista de la compra" en Tandoor. Solo mantiene la cantidad con unidades de compra (g, kg, ml, l, latas, botes...) o sin unidad; con cucharadas, tazas, dientes, etc. apunta solo el producto.

- Favoritas, guardadas en un libro de recetas del servidor marcado con `#KTSHNFAV` en la descripción. Se mantiene esa marca por compatibilidad con kitshn.

- La pantalla no se bloquea mientras hay una receta o el modo cocina abiertos. No requiere permisos: se marca la ventana en la que se muestra la receta (`View.keepScreenOn`), también cuando se abre en un diálogo desde la búsqueda.

## Qué se ha eliminado respecto a kitshn

Plan de comidas, lista de la compra y su base de datos local, libros de recetas (salvo favoritas), creación, edición, borrado e importación de recetas, importación con IA, selección múltiple, enlaces públicos y envoltorio de enlaces de kitshn, registro de cocinado y valoraciones, donaciones, informes de fallo (ACRA), inicio de sesión mediante navegador integrado, pantallas de bienvenida, imágenes y vídeos, esquemas de color y fuentes propias, idiomas distintos de español e inglés, los ajustes de tiempo de espera de red, la lista de licencias dentro de la app y las versiones para iOS, escritorio y web.

## Seguridad

- Las credenciales (token o cookie de sesión) se cifran con AES-256-GCM. La clave se genera dentro del Android Keystore (StrongBox si el dispositivo lo tiene, TEE en caso contrario) y no es exportable. La contraseña no se guarda.

- Se ha sustituido `androidx.security:security-crypto` (EncryptedSharedPreferences), que Google ha marcado como obsoleta, por una implementación directa sobre el Keystore.

- Se admiten HTTP y HTTPS; el esquema lo decide el usuario al introducir la URL del servidor. Con HTTP el token viaja sin cifrar salvo que la conexión vaya por un túnel cifrado (p. ej. Tailscale). Se aceptan las CA instaladas por el usuario para admitir servidores con certificado de una CA privada.

- Copia de seguridad y transferencia entre dispositivos desactivadas.

- La app no envía datos a ningún servicio salvo a tu servidor Tandoor.

- La única escritura que hace en el servidor es crear el libro de favoritas (la primera vez) y añadir o quitar entradas en él. Por eso el token necesita permiso de escritura.

## Inicio de sesión

Se puede entrar con un token de API de Tandoor (empieza por `tda_`) o con usuario y contraseña. Con usuario y contraseña la app guarda la cookie de sesión, no la contraseña. El token es preferible: se puede revocar desde Tandoor sin cambiar la contraseña.

## Compilación

El APK se compila con GitHub Actions (`.github/workflows/android.yml`) en cada push a `main`. El resultado se publica como versión preliminar con la etiqueta `ultima` (no se suben artefactos de ejecución: cuentan para la cuota de almacenamiento de Actions de la cuenta).

En `main` el workflow exige los secretos de firma y se detiene si faltan: no publica nunca un APK firmado con otra clave. Los pull requests solo compilan la variante debug, sin secretos y con permisos de lectura. Para crear la clave:

1. Genera un almacén de claves:

   `keytool -genkeypair -v -keystore release.jks -alias recipes4android -keyalg RSA -keysize 4096 -validity 10000`

2. Codifícalo en base64:

   `base64 -w0 release.jks > release.jks.b64`

3. Crea en GitHub (Settings > Secrets and variables > Actions) los secretos `SIGNING_KEYSTORE_BASE64` (contenido de `release.jks.b64`), `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS` y `SIGNING_KEY_PASSWORD`.

Guarda `release.jks` y sus contraseñas fuera del repositorio. Con los secretos presentes el workflow compila la variante release, minificada y firmada.

Compilación local: `./gradlew :androidApp:assembleDebug` (JDK 21 y Android SDK). Requiere Android 8.0 (API 26) o superior.

## Licencia

GPL-3.0, heredada de kitshn. Ver `LICENSE`.

La app no incluye la lista de licencias de terceros. Las dependencias directas están en `gradle/libs.versions.toml` y cada una conserva su licencia: Kotlin y kotlinx, AndroidX y Jetpack Compose, Compose Multiplatform, Ktor, OkHttp, Koin, Multiplatform Settings, Kermit, Multiplatform Markdown Renderer, compose-placeholder, Human-Readable y uri-kmp.

Contribuyentes: ver la pestaña de contribuyentes de este repositorio y la de [kitshn](https://github.com/kitshn-app/kitshn/graphs/contributors).
