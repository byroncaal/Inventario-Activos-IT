# Activo IT

Aplicación Android nativa (Java) para gestionar el inventario de activos tecnológicos de una organización: laptops, monitores, impresoras y más. Permite saber qué equipos existen, quién los tiene, dónde están y cuándo vence su garantía.

## Características

- **Inicio de sesión con Google (SSO)** mediante Firebase Authentication: un toque en *Continuar con Google* sirve para registrarse o iniciar sesión, sin crear ni recordar otra contraseña.
- **Login y registro locales** con usuario y contraseña. Las contraseñas se guardan como hash SHA-256, nunca en texto plano.
- **Monitoreo en tiempo real con Firebase Analytics:** desde la consola de Firebase se ven los usuarios activos, las pantallas visitadas y los eventos de uso de la app mientras ocurren.
- **CRUD completo de activos:** crear, listar, ver detalle, editar y eliminar (con confirmación).
- **Buscador** por etiqueta, marca, modelo, serie o estado.
- **Dashboard** con total de activos, activos vigentes, gráfica de barras por tipo y dona de estado (vistas personalizadas con `Canvas`).
- **Base de datos local SQLite:** los activos funcionan sin internet.
- **Ficha técnica con la API de Icecat:** consulta por Marca y Modelo y autocompleta Tipo, Procesador, RAM, Almacenamiento y Sistema operativo.
- **Escáner de QR y códigos de barras** (ML Kit) para Etiqueta y Serie.
- **Foto del equipo** desde galería o cámara.
- **Cerrar sesión** desde el menú de la pantalla principal.
- Diseño oscuro con Material Design 3: tarjetas translúcidas, degradados y fotos rectangulares.
- Selector de fecha nativo y validación campo por campo.

## Acceso con Google (SSO)

El botón **Continuar con Google** abre el flujo de Google de Firebase en el navegador, donde eliges tu cuenta y vuelves a la app ya autenticado.

- Si la cuenta es nueva, se registra automáticamente. Si ya existía, inicia sesión.
- La sesión se conserva: al volver a abrir la app se entra directo a la pantalla principal.
- El saludo "Hola, nombre" aparece debajo del título cuando se entra con Google.
- El acceso local con usuario y contraseña sigue disponible como alternativa.

## Monitoreo en tiempo real (Firebase)

La app envía datos de uso a **Firebase Analytics**. Para verlos:

1. Entra a la consola de Firebase y abre el proyecto.
2. Ve a **Analytics → Tiempo real** para ver usuarios activos y eventos de los últimos minutos.
3. Usa **DebugView** durante el desarrollo para ver los eventos de un dispositivo de pruebas al instante.

## Arquitectura

Arquitectura por capas con separación de responsabilidades parecida a MVC, apoyada en el patrón **DAO**. El código está organizado en dos paquetes principales: `ui` (pantallas y vistas) y `data` (modelos y acceso a datos).

| Capa               | Clases                                                                                                                                |
| ------------------ | ------------------------------------------------------------------------------------------------------------------------------------- |
| Presentación       | `LoginActivity`, `RegistroActivity`, `MainActivity`, `agregar_activo`, `detalle_activo`, `ActivoAdapter`, `BarChartView`, `DonutView` |
| Autenticación      | `LoginActivity` (SSO de Google con Firebase Authentication) y login local con `UsuarioDao`                                            |
| Datos              | `ActivoDbHelper` (esquema), `ActivoDao`, `UsuarioDao`                                                                                 |
| Servicios externos | Firebase Authentication y Analytics, `IcecatRetrofitClient`, `IcecatApiService`, `IcecatConfig`, ML Kit Code Scanner, `FileProvider` |
| Utilidades         | `PasswordUtils`                                                                                                                       |

### Modelos

- `Activo`: modelo principal con 19 atributos. Implementa `Serializable` para viajar entre pantallas por `Intent`.
- `usuarios`: tabla manejada por `UsuarioDao` (`username` único y `password_hash`).
- `FichaTecnica`: modelo interno y temporal con los datos extraídos del JSON de Icecat.

### Base de datos

Archivo `activo_it.db` con dos tablas:

- `activos`: id, etiqueta, tipo, marca, modelo, serie, estado, asignado, departamento, ubicación, procesador, RAM, almacenamiento, sistema operativo, fecha de compra, fecha de garantía, proveedor, valor, observaciones y foto (Uri como texto).
- `usuarios`: id, username y password_hash.

Las cuentas de Google las administra Firebase Authentication; no se guardan en `activo_it.db`.

## Tecnologías

- Java, Android Studio, Material Design 3
- SQLite (`SQLiteOpenHelper`)
- Firebase Authentication (acceso con Google) y Firebase Analytics
- Retrofit + Gson
- Google ML Kit Code Scanner
- RecyclerView, FileProvider, Activity Result API

## Configuración

1. Clona el repositorio y ábrelo en Android Studio.
2. **Firebase:** crea un proyecto en la consola de Firebase y registra la app con el paquete `com.example.activo_it`.
   - Agrega tu huella **SHA-1** de depuración (`./gradlew signingReport`) en la configuración de la app.
   - En **Authentication → Sign-in method**, habilita **Google**.
   - Descarga tu propio `google-services.json` y colócalo en la carpeta `app/`. Este archivo no se sube al repositorio.
3. Define las credenciales de Icecat como campos de `BuildConfig`: `ICECAT_API_TOKEN` e `ICECAT_CONTENT_TOKEN`. No las subas al repositorio.
4. Si tienes cuenta propia de Icecat, cambia `SHOPNAME` en `IcecatConfig`. Por defecto usa la cuenta demo pública `openIcecat-live`.
5. Sincroniza Gradle y ejecuta en un dispositivo o emulador Android.

## Uso rápido

- Pulsa **Continuar con Google** para entrar con tu cuenta, o usa el usuario inicial `admin` / contraseña `admin123`. Cambia esa contraseña o crea tu propia cuenta desde **Regístrate**.
- Para cerrar sesión, abre el menú de tres puntos de la pantalla principal y elige **Cerrar sesión**.
- Para la guía completa paso a paso, consulta el manual de usuario en la carpeta `Documentos`.

## Permisos

- `CAMERA`: tomar fotos del equipo y escanear códigos.
- `INTERNET`: consultar la ficha técnica en Icecat, iniciar sesión con Google y enviar datos de uso a Firebase.

## Documentación

En la carpeta `Documentos`:

- `Activo_IT_Manual_de_Usuario.pdf`

## Posibles mejoras

- Roles de usuario (administrador y usuario) y pantalla para gestionar cuentas.
- Eventos personalizados de Analytics para el alta, edición y eliminación de activos.
- Migrar a Room con ViewModel y LiveData.
- Agregar *salt* al hash de contraseñas locales (bcrypt o PBKDF2).
- Guardar las fotos en almacenamiento interno.
- Recuperación de contraseña para el acceso local.
