<div align="center">

# MyCiclo

**Seguimiento del ciclo y registro visual del patrón de saliva con EVA**

![Android](https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-C04C8C)
![Arquitectura](https://img.shields.io/badge/Arquitectura-MVVM-A1306E)

</div>

MyCiclo es una aplicación Android para las clientas que usan **EVA**, un microscopio de bolsillo que muestra el patrón de cristalización de la saliva. La app indica en qué día y fase del ciclo está la usuaria, le entrega una recomendación breve y le permite fotografiar y clasificar lo que ve en EVA. Toda la información se guarda **solo en el celular**: nada se sube a un servidor.

Proyecto desarrollado por el **Grupo 3** para la asignatura **DSY1105 · Desarrollo de Aplicaciones Móviles** (Evaluación Parcial 2).

---

## Tabla de contenidos

- [Funcionalidades](#funcionalidades)
- [Tecnologías](#tecnologías)
- [Arquitectura](#arquitectura)
- [Persistencia de datos](#persistencia-de-datos)
- [Recursos nativos y privacidad](#recursos-nativos-y-privacidad)
- [Cómo ejecutar](#cómo-ejecutar)
- [Pruebas](#pruebas)
- [Estado del proyecto](#estado-del-proyecto)
- [Equipo](#equipo)

---

## Funcionalidades

| Pantalla | Descripción |
| --- | --- |
| **Inicio** | Recomendación según la fase estimada del ciclo (varía en cada visita), probabilidad de embarazo baja / media / alta y «Día X de tu ciclo» en tipografía grande. Si no hay ciclo registrado, muestra un estado vacío que invita a registrarlo. |
| **EVA** | Fotografía del patrón con la cámara frontal o desde la galería, vista previa con «Repetir» o «Guardar», clasificación del patrón (sin helecho / parcial / marcado), galería de registros por fecha y eliminación con confirmación. Antes de la primera captura avisa que la foto se guarda solo en el celular. |
| **Perfil** | Bienvenida, video tutorial de EVA y preguntas frecuentes. |
| **Configuración** | Formulario de datos personales y duración promedio del ciclo, con validación por campo y confirmación animada al guardar. Accesible desde la tuerca en cualquier pantalla. |
| **Login** | Pantalla de entrada a la aplicación. |
| **Calendario** | Registro del inicio del periodo *(en desarrollo)*. |

Los indicadores de salud muestran siempre la leyenda *«Orientativo, no reemplaza una evaluación profesional»*.

## Tecnologías

| Área | Herramienta |
| --- | --- |
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3, Material Icons Extended |
| Navegación | Navigation Compose |
| Persistencia | Room 2.8 sobre SQLite (con kapt) |
| Estado | ViewModel + StateFlow + corrutinas |
| Multimedia | Media3 ExoPlayer (video local) |
| Build | Gradle 9.6, Android Gradle Plugin 9.4 |
| SDK | `minSdk 33` · `targetSdk 37` |

## Arquitectura

El proyecto sigue el patrón **MVVM** con una capa de repositorio. Cada capa solo conoce a la siguiente: las pantallas observan el estado del ViewModel, el ViewModel llama al repositorio y el repositorio habla con la base de datos.

```mermaid
flowchart TD
    V["View<br/>pantallas en Compose"] -- "eventos del usuario" --> VM["ViewModel<br/>estado (StateFlow) y validaciones"]
    VM -- "estado observable" --> V
    VM --> R["Repository<br/>acceso a los datos"]
    R --> D["DAO<br/>consultas Room"]
    D --> DB[("SQLite<br/>myciclo_room.db")]
    VM --> U["utils<br/>cámara y compresión de fotos"]
```

```
app/src/main/java/com/example/myciclo/
├── MainActivity.kt          Punto de entrada: base de datos, repositorios, ViewModels y NavHost
├── model/                   Entidades Room, DAO, AppDatabase y lógica del ciclo
├── data/                    Base SQLite del perfil (SQLiteOpenHelper)
├── repository/              Intermediarios entre la base de datos y los ViewModels
├── viewmodel/               Estado de cada pantalla, UIState y errores de formularios
├── view/                    Pantallas en Compose
│   └── components/          Componentes reutilizables (tarjetas, leyendas)
├── utils/                   Cámara frontal, copia y compresión de imágenes
└── ui/theme/                Colores, tipografía y tema
```

## Persistencia de datos

La app usa **Room** con tres tablas:

| Tabla | Contenido |
| --- | --- |
| `ciclos` | Fecha de inicio del periodo, duración del ciclo y del periodo |
| `fotos_eva` | Fecha, ruta de la imagen, momento de registro y patrón marcado |
| `configuracion` | Datos personales, duración promedio del ciclo y preferencias de la app |

Las fotos se guardan como archivos JPG en el almacenamiento privado de la app (`filesDir/eva`) y la base de datos guarda solo su ruta. El perfil usa además una tabla `usuario` gestionada con `SQLiteOpenHelper`.

Para inspeccionar la base de datos con la app en ejecución: **View → Tool Windows → App Inspection → Database Inspector**.

## Recursos nativos y privacidad

- **Cámara:** permiso `CAMERA` solicitado en tiempo de ejecución; la foto se escribe en un archivo privado mediante `FileProvider`.
- **Galería:** selector de imágenes del sistema (`GetContent`); solo se accede a la imagen elegida, sin permisos de almacenamiento.
- **Video:** reproducción local del tutorial con Media3.
- **Imágenes livianas:** cada foto se reduce a 1280 px por lado y se guarda en JPEG calidad 80 (de 3–5 MB a ~150–300 KB).
- **Datos solo en el dispositivo:** la base de datos y las fotos están excluidas del respaldo automático en la nube.

## Cómo ejecutar

**Requisitos**

- Android Studio (versión estable reciente, compatible con AGP 9.4)
- Emulador o dispositivo con **Android 13 (API 33)** o superior

**Pasos**

1. Clonar el repositorio:
   ```bash
   git clone <url-del-repositorio>
   ```
2. Abrir la carpeta del proyecto en Android Studio y esperar la sincronización de Gradle.
3. Seleccionar un emulador o dispositivo y presionar **Run ▶**.

Para compilar desde la terminal:

```bash
./gradlew assembleDebug
```

## Pruebas

```bash
./gradlew testDebugUnitTest
```

Las pruebas unitarias (`CalculadoraCicloTest`) verifican el cálculo del día del ciclo, la fase y la probabilidad de embarazo.

## Estado del proyecto

Avance correspondiente a la Evaluación Parcial 2. Próximos pasos:

- [ ] Pantalla Calendario para registrar el inicio del periodo
- [ ] Formulario de registro de usuaria
- [ ] Estadísticas a partir de los patrones de EVA registrados
- [ ] Recordatorios configurables

## Equipo

**Grupo 3**

| Integrante |
| --- | --- |
| Vicente Sandoval |
| Pablo Gatica |
| Fabian Palma |

### Autoría de esta entrega

Las siguientes partes fueron desarrolladas por **Vicente Sandoval**:

- Conexión con Retrofit al bucket S3 y visor de imágenes con zoom.
- Calendario con fases que rotan según el inicio del período.
- Pruebas unitarias de los ViewModel (100 % de cobertura de métodos) y pruebas de interfaz.
- Microservicio Spring Boot para subir y borrar imágenes en S3, desplegado en EC2.
- Subida y eliminación de fotos de EVA en la nube, con IP del servidor configurable.
- Firma de la aplicación para su publicación.

Las clases y funciones correspondientes llevan la etiqueta `@author Vicente Sandoval`.

---

<div align="center">
Proyecto académico · DSY1105 Desarrollo de Aplicaciones Móviles · 2026
</div>
