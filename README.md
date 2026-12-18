# Contador de días

Widget sobrio para Android (probado en diseño para Honor X6c · MagicOS 9 · Android 15).

- Cuenta los días desde una fecha de inicio.
- Botón de reinicio en el widget (pide confirmación).
- La fuente del número cambia cada 10 días (8 fuentes, luego vuelve a la primera).
- Opción para verlo en la pantalla de bloqueo.
- El APK se compila solo en GitHub Actions.

## 1. Subir a GitHub

1. Crea un repositorio nuevo (puede ser privado).
2. Sube **todo el contenido** de esta carpeta, incluida la carpeta oculta `.github`.
   - Desde un ordenador: arrastra la carpeta en *Add file → Upload files*, o usa `git push`.
   - Si `.github/workflows/build-apk.yml` no aparece en el repo, créalo con *Add file → Create new file*, escribe esa ruta exacta y pega el contenido del archivo.
3. La rama debe llamarse `main` o `master`.

## 2. Compilar el APK

Cada vez que subes cambios se ejecuta *Actions → Build APK* (tarda unos 3-5 minutos).
También puedes lanzarlo a mano con *Run workflow*.

## 3. Descargar e instalar en el móvil

1. En el repo, abre **Releases → Contador de días (última versión)**.
2. Descarga `contador-dias.apk`.
3. Ábrelo. Android pedirá permiso para «instalar apps desconocidas» para tu navegador: acéptalo.

Las siguientes versiones se instalan encima de la anterior sin perder el contador
(el APK siempre se firma con la misma clave, `app/debug.keystore`).

## 4. Usarlo

- **Widget:** mantén pulsada la pantalla de inicio → *Widgets* → *Contador de días*.
  También hay un botón *Añadir widget al inicio* dentro de la app.
- **Reiniciar:** botón ⟳ del widget o botón dentro de la app.
- **Cambiar fecha de inicio:** dentro de la app, por si ya llevas días contando.
- **Pantalla de bloqueo:** Android 15 / MagicOS no permiten widgets ahí. Activa el interruptor
  *Mostrar en pantalla de bloqueo* en la app: se publica una notificación fija con el contador.
  Si no aparece el número, en Ajustes → Notificaciones, pantalla de bloqueo, elige mostrar el contenido completo
  (la ruta exacta cambia según la versión de MagicOS).

## Para que se actualice a medianoche (Honor)

MagicOS cierra apps en segundo plano de forma agresiva. En Ajustes → Batería → Inicio de aplicaciones
(o «Inicio de apps») → *Contador de días* → gestionar manualmente y permite inicio automático,
inicio secundario y actividad en segundo plano.

## Personalizar

| Qué | Dónde |
| --- | --- |
| Cada cuántos días cambia la fuente | `DAYS_PER_FONT` en `Renderer.kt` |
| Qué fuentes se usan | `android:fontFamily` de `tv_0`…`tv_7` en `res/layout/widget_counter.xml` y `notification_counter.xml`, y la lista `FONT_FAMILIES` en `Renderer.kt` (mismo orden) |
| Fuente propia | Pon el `.ttf` en `res/font/` y usa `android:fontFamily="@font/mi_fuente"` |
| Colores | `res/values/colors.xml` y `res/drawable/widget_bg.xml` |
| Textos | `res/values/strings.xml` |

## Nota sobre la firma

`app/debug.keystore` es una clave de depuración pública y sirve solo para que las actualizaciones
se instalen encima. Si compartes el repo, genera la tuya con:

```
keytool -genkeypair -keystore app/debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 36500 -dname "CN=Contador"
```

## Estructura

```
.github/workflows/build-apk.yml   compila y publica el APK
app/src/main/java/.../            Kotlin: widget, app, notificación, reinicio
app/src/main/res/                 layouts, iconos, temas y textos
```
