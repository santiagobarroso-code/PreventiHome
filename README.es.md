# PreventiHome

[English](README.md) · **Español** · [📄 Ver documentación técnica](docs/DOCUMENTACION.md)

PreventiHome es una app Android de fisioterapia en casa. Conecta a tres roles: el paciente agenda citas y sigue sus ejercicios, el fisioterapeuta atiende citas y crea consultas, y el administrador gestiona los usuarios.

Proyecto académico individual para la materia Desarrollo de Aplicaciones Móviles, UDLAP (marzo – mayo 2026).

![Login, inicio del paciente y ejercicios](docs/screenshots/01.webp)

![Citas pendientes, panel del fisioterapeuta y panel del administrador](docs/screenshots/02.webp)

## Tecnología

Kotlin · MVVM · Hilt · Coroutines + StateFlow · Firebase Authentication (correo y Google) · Cloud Firestore · Biometric · Navigation Component · ViewBinding · Coil

## Cómo correrlo

1. Abre el proyecto en Android Studio.
2. Crea un proyecto en Firebase, registra la app con el paquete `com.example.preventihome` y pon tu `google-services.json` en `app/`.
3. Activa **Authentication** (correo/contraseña y Google) y **Cloud Firestore**.
4. Sincroniza Gradle y corre la app en un emulador o teléfono (Android 8 o mayor).

Cómo crear las cuentas de cada rol y los datos de prueba: [documentación técnica](docs/DOCUMENTACION.md).

## Autor

- **Santiago Barroso:** desarrollo completo de la app. · [Portafolio](https://santiagobarroso-code.github.io/projects/preventihome)

---

© 2026 Santiago Barroso. Todos los derechos reservados. Este código se comparte solo como muestra de trabajo.
