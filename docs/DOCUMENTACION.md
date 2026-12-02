# PreventiHome · Documentación técnica

[← Volver al README](../README.es.md) · [English version](DOCUMENTATION.md)

## Roles y funcionalidades

### Paciente
- Agendar citas con un fisioterapeuta (`AgendarCitaFragment`).
- Ver sus citas y su historial de consultas (`MisCitasFragment`, `HistorialFragment`, `DetalleConsultaFragment`).
- Ver ejercicios filtrados por zona, recomendados o según la patología de su consulta activa (`EjerciciosFragment`, `EjercicioDetalleFragment`).
- Evaluar cada ejercicio (bien, regular o mal) y ver su progreso.
- Editar su perfil y su contraseña (`PerfilFragment`).

### Fisioterapeuta
- Ver a sus pacientes (`FisioHomeFragment`).
- Ver y atender citas pendientes (`CitasFisioFragment`).
- Crear una consulta a partir de una cita, con patología, diagnóstico y notas (`CrearConsultaFragment`).
- Ver el historial de pacientes atendidos (`HistorialFisioFragment`).

### Administrador
- Ver el total de fisioterapeutas y pacientes.
- Crear usuarios con su rol y eliminarlos (`AdminFragment`).

## Inicio de sesión

- Correo y contraseña, Google o huella digital.
- **El rol depende del final del correo:**

| Correo | Rol |
|---|---|
| `…@admin.preventihome.com` | Administrador |
| `…@fisio.preventihome.com` | Fisioterapeuta |
| Cualquier otro | Paciente |

- Desde la pantalla de registro solo se pueden crear **pacientes**. Las cuentas de fisioterapeuta y administrador las crea un administrador desde su panel.
- Para el inicio con huella, la contraseña se guarda **cifrada** con una llave del Android Keystore (`utils/Prefs.kt`). Se borra al cerrar sesión.

## Arquitectura

```
UI (Fragments + ViewBinding)
     ↕
ViewModel (StateFlow + Coroutines)
     ↕
Repository
     ↕
Firebase Auth / Cloud Firestore
```

- **Patrón:** MVVM, con `ui/`, `viewmodel/`, `domain/model/` y `data/repository/` separados.
- **Inyección de dependencias:** Hilt (`di/AppModule`).
- **Backend:** Firebase, sin servidor propio.

## Tecnología

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje |
| Hilt | Inyección de dependencias |
| Coroutines + StateFlow | Estado de las pantallas y llamadas asíncronas |
| Firebase Authentication | Correo/contraseña y Google |
| Cloud Firestore | Base de datos |
| Biometric (androidx.biometric) | Inicio de sesión con huella |
| Navigation Component | Navegación entre pantallas |
| ViewBinding | Acceso a las vistas |
| Coil | Carga de imágenes de los ejercicios |

## Datos en Firestore

| Colección | Contenido |
|---|---|
| `users/{uid}` | `email`, `nombre`, `rol` (`paciente`, `fisio` o `admin`) |
| `citas` | `pacienteId`, `pacienteNombre`, `pacienteEmail`, `fisioId`, `fechaCita`, `motivo`, `estado` (`pendiente`, `atendida`, `cancelada`), `consultaId`, `creadaEn` |
| `consultas` | `pacienteId`, `fisioId`, `fecha`, `patologia`, `diagnostico`, `notas`, `ejerciciosIds`, `estado` |
| `ejercicios` | Catálogo de ejercicios (ver abajo) |
| `usuarios/{uid}/progreso` | Evaluaciones del paciente sobre sus ejercicios |

## Datos de prueba

La app no trae ejercicios; se crean en Firestore, en la colección `ejercicios`, con **Agregar documento** e ID automático:

| Campo | Tipo | Ejemplo |
|---|---|---|
| `nombre` | string | Flexión de rodilla |
| `descripcion` | string | Acostado boca arriba, dobla la rodilla lentamente… |
| `zona` | string | Rodilla |
| `tipo` | string | Movilidad |
| `dificultad` | number | 1 |
| `series` | number | 3 |
| `repeticiones` | number | 10 |
| `imagen_url` | string | (enlace a una imagen, o vacío) |
| `activo` | boolean | true |
| `chef_recomendado` | boolean | true (aparece con la etiqueta "Recomendado") |
| `patologias` | array | gonalgia |

**Cuentas:**
1. En Firebase → **Authentication → Agregar usuario**, crea `demo@admin.preventihome.com` con una contraseña.
2. Inicia sesión en la app con esa cuenta; el documento en `users` se crea solo, con el rol `admin`.
3. Desde el panel del administrador crea un fisioterapeuta y un paciente.
4. Como paciente, agenda una cita; como fisioterapeuta, atiéndela y crea una consulta.

## Estructura

```
app/src/main/java/com/example/preventihome/
├── ui/
│   ├── auth/          Login y registro
│   ├── patient/       Pantallas del paciente
│   ├── physio/        Pantallas del fisioterapeuta
│   ├── admin/         Panel del administrador
│   └── MainActivity.kt
├── viewmodel/         Auth, Cita, Consulta, Ejercicio, Progreso, Admin, Perfil
├── domain/model/      User, Cita, Consulta, Ejercicio, Progreso
├── data/
│   ├── repository/    Acceso a datos por dominio
│   └── remote/        FirebaseAuthSource, FirestoreSource
├── di/                Módulo de Hilt
└── utils/             Prefs (credenciales cifradas)
```

## Configuración

1. Abre el proyecto en Android Studio.
2. En la consola de Firebase, crea un proyecto y registra la app con el paquete `com.example.preventihome`.
3. Descarga `google-services.json` y ponlo en `app/`. Está en el `.gitignore`: cada quien usa el suyo.
4. Activa **Authentication** (correo/contraseña y Google) y **Cloud Firestore**.
5. Para el inicio con Google, agrega la huella SHA-1 de tu equipo en la configuración de la app en Firebase.
6. Sincroniza Gradle y corre la app (minSdk 26, Android 8 o mayor).
