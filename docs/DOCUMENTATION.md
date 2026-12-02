# PreventiHome · Technical documentation

[← Back to README](../README.md) · [Versión en español](DOCUMENTACION.md)

## Roles and features

### Patient
- Book appointments with a physiotherapist (`AgendarCitaFragment`).
- See their appointments and consultation history (`MisCitasFragment`, `HistorialFragment`, `DetalleConsultaFragment`).
- See exercises filtered by body area, recommended, or by the condition of their active consultation (`EjerciciosFragment`, `EjercicioDetalleFragment`).
- Rate each exercise (good, okay or bad) and see their progress.
- Edit their profile and password (`PerfilFragment`).

### Physiotherapist
- See their patients (`FisioHomeFragment`).
- See and handle pending appointments (`CitasFisioFragment`).
- Create a consultation from an appointment, with condition, diagnosis and notes (`CrearConsultaFragment`).
- See the history of patients seen (`HistorialFisioFragment`).

### Admin
- See the total of physiotherapists and patients.
- Create users with their role and delete them (`AdminFragment`).

## Sign in

- Email and password, Google or fingerprint.
- **The role depends on the end of the email:**

| Email | Role |
|---|---|
| `…@admin.preventihome.com` | Admin |
| `…@fisio.preventihome.com` | Physiotherapist |
| Any other | Patient |

- The sign-up screen can only create **patients**. Physiotherapist and admin accounts are created by an admin from their panel.
- For fingerprint sign-in, the password is stored **encrypted** with an Android Keystore key (`utils/Prefs.kt`). It is deleted on sign-out.

## Architecture

```
UI (Fragments + ViewBinding)
     ↕
ViewModel (StateFlow + Coroutines)
     ↕
Repository
     ↕
Firebase Auth / Cloud Firestore
```

- **Pattern:** MVVM, with `ui/`, `viewmodel/`, `domain/model/` and `data/repository/` kept apart.
- **Dependency injection:** Hilt (`di/AppModule`).
- **Backend:** Firebase, no own server.

## Tech stack

| Technology | Use |
|---|---|
| Kotlin | Language |
| Hilt | Dependency injection |
| Coroutines + StateFlow | Screen state and async calls |
| Firebase Authentication | Email/password and Google |
| Cloud Firestore | Database |
| Biometric (androidx.biometric) | Fingerprint sign-in |
| Navigation Component | Navigation between screens |
| ViewBinding | Access to views |
| Coil | Loading exercise images |

## Data in Firestore

| Collection | Content |
|---|---|
| `users/{uid}` | `email`, `nombre`, `rol` (`paciente`, `fisio` or `admin`) |
| `citas` | `pacienteId`, `pacienteNombre`, `pacienteEmail`, `fisioId`, `fechaCita`, `motivo`, `estado` (`pendiente`, `atendida`, `cancelada`), `consultaId`, `creadaEn` |
| `consultas` | `pacienteId`, `fisioId`, `fecha`, `patologia`, `diagnostico`, `notas`, `ejerciciosIds`, `estado` |
| `ejercicios` | Exercise catalog (see below) |
| `usuarios/{uid}/progreso` | The patient's ratings of their exercises |

## Test data

The app does not include exercises; create them in Firestore, in the `ejercicios` collection, with **Add document** and an automatic ID:

| Field | Type | Example |
|---|---|---|
| `nombre` | string | Flexión de rodilla |
| `descripcion` | string | Acostado boca arriba, dobla la rodilla lentamente… |
| `zona` | string | Rodilla |
| `tipo` | string | Movilidad |
| `dificultad` | number | 1 |
| `series` | number | 3 |
| `repeticiones` | number | 10 |
| `imagen_url` | string | (link to an image, or empty) |
| `activo` | boolean | true |
| `chef_recomendado` | boolean | true (shows the "Recomendado" tag) |
| `patologias` | array | gonalgia |

**Accounts:**
1. In Firebase → **Authentication → Add user**, create `demo@admin.preventihome.com` with a password.
2. Sign in to the app with that account; the `users` document is created automatically, with the `admin` role.
3. From the admin panel, create a physiotherapist and a patient.
4. As the patient, book an appointment; as the physiotherapist, handle it and create a consultation.

## Structure

```
app/src/main/java/com/example/preventihome/
├── ui/
│   ├── auth/          Sign in and sign up
│   ├── patient/       Patient screens
│   ├── physio/        Physiotherapist screens
│   ├── admin/         Admin panel
│   └── MainActivity.kt
├── viewmodel/         Auth, Cita, Consulta, Ejercicio, Progreso, Admin, Perfil
├── domain/model/      User, Cita, Consulta, Ejercicio, Progreso
├── data/
│   ├── repository/    Data access by domain
│   └── remote/        FirebaseAuthSource, FirestoreSource
├── di/                Hilt module
└── utils/             Prefs (encrypted credentials)
```

## Setup

1. Open the project in Android Studio.
2. In the Firebase console, create a project and register the app with the package `com.example.preventihome`.
3. Download `google-services.json` and put it in `app/`. It is in `.gitignore`: everyone uses their own.
4. Turn on **Authentication** (email/password and Google) and **Cloud Firestore**.
5. For Google sign-in, add your computer's SHA-1 fingerprint in the app settings in Firebase.
6. Sync Gradle and run the app (minSdk 26, Android 8 or later).
