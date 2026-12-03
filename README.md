# Master Martini – App de contenidos técnicos

Aplicación Android para **Master Martini Chile SPA**, comercializadora de insumos para alimentos. Entrega videos técnicos, recetas, cursos y eventos a clientes y emprendedores de panaderías, pastelerías y negocios gastronómicos, y permite al administrador publicar y gestionar el catálogo de videos.

Está pensada para personas mayores y con distinto manejo digital: botones grandes, textos claros, buen contraste, modo de letra grande y todo en español.

## Integrantes

- Vicente Briones
- Matías González
- Luisana Rivero

## Enlaces

| Recurso | Enlace |
|---|---|
| Repositorio de la app | https://github.com/Vi-Briones/App-Duoc-apk |
| Repositorio del backend (microservicios) | https://github.com/luisananayarit/app-duoc-apk-back |

## Funcionalidades

### Cuenta y sesión
- **Registro** con nombre, correo, teléfono (+56), tipo de negocio y contraseña con confirmación, guardado en el backend.
- **Login** contra el backend (JWT). Según el rol de la cuenta se abre la parte de **cliente** o de **administrador**.
- **Sesión guardada**: no pide el login cada vez que se abre la app mientras el token siga vigente (no se guarda la contraseña).
- **Recuperar contraseña** (envío simulado).
- **Formularios validados por campo**: ícono, borde rojo y mensaje de error que desaparece al corregir.

### Cliente
- **Videos**: catálogo desde el backend con miniaturas, buscador por nombre o categoría (ignora tildes y mayúsculas), reproductor Media3 (MP4 en S3 privado con URL prefirmada, streaming y YouTube) y conteo de vistas. El catálogo queda en caché local (Room) para verse sin conexión.
- **Recetas**: ficha con ingredientes y pasos, y **calculadora de porciones** que ajusta las cantidades.
- **Cursos**: lecciones que se abren en orden, **preguntas** al final de cada lección con explicación de la respuesta, botón **"Ponlo en práctica"** que lleva a una receta relacionada, barra de avance y **certificado** con nombre y fecha al terminar el curso.
- **Insignias (logros)**: Primer paso, Respuestas perfectas, una por cada curso terminado y "Maestro Master Martini" al completar todos.
- **Eventos**: detalle del evento y **confirmar o cancelar asistencia**.
- **Información de productos (API externa)**: búsqueda de insumos en Open Food Facts, con los datos traducidos al español.
- **Perfil**: datos del usuario, videos guardados, insignias y cierre de sesión.
- El avance de cursos, los eventos confirmados y los videos guardados se guardan en el teléfono **por cuenta**.

### Administrador
- **Panel**: video más visto (dato real del backend), receta más vista y personas cursando (datos de ejemplo).
- **Publicar video**: elige un MP4 y una miniatura de la galería; la app pide al backend una URL de subida prefirmada, sube el archivo a S3 y registra el video. La app nunca tiene credenciales de AWS.
- **Catálogo**: ver, editar o reemplazar y quitar videos.

### Experiencia de uso
- **Transiciones** animadas entre pantallas y animaciones en mensajes, preguntas y cambios de contenido.
- **Modo de letra grande** en las pantallas de detalle.
- **Recurso nativo**: vibración al guardar un video y al ganar una insignia (permiso `VIBRATE`).
- El reproductor mantiene el video al girar la pantalla y se pausa cuando la app pasa a segundo plano.

## Arquitectura

```
App Android (Retrofit) ──HTTP──► API Gateway :9090 ──► identidad-service :9096 ──► RDS MySQL
                                     │                └─► contenido-service :9091 ──► RDS MySQL + S3
                                     └── Eureka :8761 (descubrimiento de servicios)
App Android (Retrofit) ──HTTPS─► Open Food Facts (API externa)
```

Cada microservicio Spring Boot (Java 21) corre en su propia instancia **EC2 con Elastic IP** en AWS; los datos están en **Amazon RDS for MySQL** y los videos en un bucket **S3 privado**. El Gateway valida el JWT y el rol antes de enrutar.

## Endpoints

Todos pasan por el API Gateway (`http://54.157.67.233:9090`). La app agrega el token JWT en cada llamada.

### identidad-service

| Método | Ruta | Acceso | Uso |
|---|---|---|---|
| POST | `/auth/register/cliente` | Público | Registrar cliente |
| POST | `/auth/login` | Público | Iniciar sesión, devuelve el JWT |
| GET | `/api/v1/usuarios/me` | Con sesión | Perfil del usuario |
| PATCH | `/api/v1/usuarios/me` | Con sesión | Cambiar teléfono o tipo de negocio |
| GET | `/api/v1/admin/usuarios` y `/{id}` | Administrador | Listar o consultar usuarios |
| POST | `/api/v1/admin/usuarios` | Administrador | Crear otro administrador |

### contenido-service (videos, CRUD)

| Método | Ruta | Acceso | Uso |
|---|---|---|---|
| GET | `/api/videos` | Con sesión | Catálogo de videos |
| GET | `/api/videos/{id}` | Con sesión | Un video con URLs nuevas |
| POST | `/api/videos/{id}/vistas` | Con sesión | Sumar una vista |
| POST | `/api/admin/videos/url-subida` | Administrador | URL prefirmada para subir a S3 |
| POST | `/api/admin/videos` | Administrador | **Crear** video |
| GET | `/api/admin/videos` | Administrador | **Leer** listado completo |
| PATCH | `/api/admin/videos/{id}` | Administrador | **Actualizar** video |
| DELETE | `/api/admin/videos/{id}` | Administrador | **Eliminar** video del catálogo |
| GET | `/api/admin/videos/mas-visto` | Administrador | Video más visto (panel) |

### API externa: Open Food Facts

| Método | Ruta | Uso |
|---|---|---|
| GET | `https://world.openfoodfacts.org/cgi/search.pl` | Buscar productos por nombre |
| GET | `https://world.openfoodfacts.org/api/v2/product/{codigo}.json` | Detalle de un producto |

## Tecnologías

- Kotlin + Jetpack Compose, Material 3 con los colores de la marca
- Navigation Compose con transiciones animadas
- MVVM: ViewModel + StateFlow
- Retrofit + OkHttp + Gson (backend y API externa)
- Room (caché local) y SharedPreferences (sesión y avance por cuenta)
- Media3 ExoPlayer
- Pruebas: JUnit 4, MockK, MockWebServer, kotlinx-coroutines-test y JaCoCo
- Backend: Spring Boot 4, Spring Cloud Gateway, Eureka, MySQL (RDS), Amazon S3

## Estructura del proyecto

```
app/src/main/java/com/example/mastermartini/
├── data/          Repositorios (auth, videos, recetas, cursos, eventos, progreso, guardados)
│   ├── local/       Room: caché del catálogo y de productos
│   ├── productos/   Cliente de Open Food Facts
│   └── remoto/      Retrofit: cliente y endpoints del backend
├── model/         Modelos (Video, Receta, Curso, Evento, Logro…)
├── navigation/    Rutas, NavHost y transiciones
├── ui/
│   ├── admin/       Pantallas del administrador
│   ├── components/  Componentes reutilizables
│   ├── screens/     Pantallas del cliente
│   └── theme/       Tema Material 3 y tipografía
├── validacion/    Reglas de validación de formularios
└── viewmodel/     ViewModels y estados de cada pantalla
```

## Cómo ejecutar

### Requisitos
- Android Studio (AGP 8.13, Kotlin 2.2) y JDK 11 o superior.
- Emulador o teléfono con **Android 7.0 (API 24) o superior** y conexión a internet.
- El backend desplegado en AWS y encendido (Learner Lab activo).

### Pasos
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Vi-Briones/App-Duoc-apk.git
   ```
2. Abrir la carpeta en **Android Studio** y esperar la sincronización de Gradle.
3. Ejecutar con **Run ▶** en el emulador o teléfono.
4. Crear una cuenta en **Crear una cuenta** e iniciar sesión como cliente. La cuenta de administrador se entrega al docente por separado (no se publican contraseñas en el repositorio).

### Instalar el APK firmado
1. Si estaba instalada la versión de desarrollo, desinstalarla primero (está firmada con otra llave).
2. Copiar `MasterMartini-release.apk` al teléfono y abrirlo, o usar `adb install MasterMartini-release.apk`.

## Pruebas unitarias

20 pruebas sobre la lógica importante de la app, con cobertura de líneas **sobre el 80 %**:

| Archivo | Qué comprueba |
|---|---|
| `CursosLogrosTest` | Lecciones en orden, preguntas, insignias, certificado y receta relacionada |
| `CatalogoVideosTest` | Catálogo y búsqueda, videos guardados, quitar video (admin) y errores en español, con MockWebServer |
| `RecetasYEventosTest` | Búsqueda de recetas y confirmar o cancelar asistencia a eventos |
| `AuthViewModelTest` | Validación de login y registro (teléfono con +56) |
| `BackendMockWebServerTest` | Login con JWT y rol administrador, y publicación de video en S3 sin enviar el token a S3, con MockWebServer |
| `ProductosRepositoryTest`, `ProductosViewModelTest`, `TraductorProductosTest` | API externa Open Food Facts |
| `CalculadoraPorcionesTest` | Ajuste de cantidades por porciones |

Ejecutar pruebas e informe de cobertura:

```bash
gradlew testDebugUnitTest jacocoTestReport jacocoTestCoverageVerification
```

El informe queda en `app/build/reports/jacoco/jacocoTestReport/html/index.html`. La verificación falla si la cobertura de líneas baja del 80 %.

## APK firmado

El APK de release se firmó con una llave propia (`.jks`) desde **Build → Generate Signed App Bundle or APK** en Android Studio. La llave y sus contraseñas **no** están en el repositorio (`*.jks` y `keystore.properties` están en `.gitignore`).

Verificar la firma:

```bash
apksigner verify --verbose --print-certs MasterMartini-release.apk
```

### Capturas

**Creación de la llave (.jks)**

![Creación del keystore](docs/capturas/keystore.png)

**APK generado**

![APK firmado generado](docs/capturas/apk-generado.png)

**Verificación de la firma**

![Verificación con apksigner](docs/capturas/verificacion-firma.png)

**App instalada desde el APK firmado**

<p>
  <img src="docs/capturas/app-instalada.png" alt="Catálogo de videos del administrador" width="280">
  <img src="docs/capturas/app-publicar.png" alt="Publicar video" width="280">
</p>

## Alcance y mejoras futuras

- Recetas, cursos y eventos están dentro de la app; el CRUD contra el backend está implementado para **videos** y **usuarios**.
- En el panel del administrador, "Receta más vista" y "Personas cursando" son datos de ejemplo.
- Mejora futura: llevar recetas, cursos y eventos al backend con el mismo esquema que los videos, para que el administrador pueda crearlos y obtener estadísticas reales.
