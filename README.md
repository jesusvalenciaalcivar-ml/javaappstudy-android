# JavaAppStudy · App Android

App móvil para aprender Java y otras tecnologías, con lecciones, glosario, trivias y logros.
La acompaña **Byte**, una mascota animada.

Consume la API REST de [java-appstudy-backend](https://github.com/jesusvalenciaalcivar-ml/java-appstudy-backend).

## Funcionalidades

- Registro, inicio y cierre de sesión, y recuperación de contraseña.
- Roadmaps de lecciones para Java, SQL, Spring y Angular (el contenido lo entrega la API).
- Lecciones con bloques de código resaltados por sintaxis.
- Progreso de lecciones: se pueden marcar y desmarcar como completadas.
- Glosario de términos.
- Trivias con puntuación.
- Logros por completar un roadmap.
- Perfil de usuario y tema claro u oscuro.

## Tecnologías

- Kotlin y Jetpack Compose (Material 3)
- Arquitectura MVVM con repositorios
- Navigation Compose
- Coroutines
- Retrofit, OkHttp y Gson
- DataStore Preferences (token de sesión y preferencias)
- Coil (imágenes y SVG)

## Estructura

```
app/src/main/java/com/jesus/javaappstudy/
├── data/
│   ├── local/        # DataStore
│   ├── remote/       # Retrofit y DTOs
│   └── repository/   # Repositorios
└── ui/
    ├── components/   # Componentes reutilizables, como la mascota
    ├── navigation/   # Rutas de la app
    ├── screens/      # Pantallas y sus ViewModels
    └── theme/        # Colores y tipografía
```

## Cómo ejecutarla

### Requisitos

- Una versión de Android Studio compatible con Android Gradle Plugin 9.1
- Android SDK 37 para compilar
- Un emulador o dispositivo con Android 7.0 (API 24) o superior
- El [backend](https://github.com/jesusvalenciaalcivar-ml/java-appstudy-backend) en ejecución en el puerto `8080`

### Pasos

1. Clona el repositorio:

   ```bash
   git clone https://github.com/jesusvalenciaalcivar-ml/javaappstudy-android.git
   ```

2. Ábrelo en Android Studio y espera a que Gradle sincronice.
3. Inicia el backend en tu computadora.
4. Ejecuta la app en un emulador.

La URL por defecto es `http://10.0.2.2:8080/`, la dirección con la que el **emulador** de Android llega a tu computadora.
Para usar un teléfono físico o un servidor remoto, cambia `BASE_URL` en
[`RetrofitClient.kt`](app/src/main/java/com/jesus/javaappstudy/data/remote/RetrofitClient.kt).

> La configuración actual usa HTTP y registra el cuerpo de las peticiones en el log, y sirve solo para desarrollo.
> Antes de publicar la app hay que usar HTTPS y desactivar ese registro.

## Autor

Jesús Alcivar · [GitHub](https://github.com/jesusvalenciaalcivar-ml)
