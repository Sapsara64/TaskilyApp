# 📋 Taskily

**Taskily** es una aplicación móvil para Android diseñada para facilitar la organización, administración y seguimiento de tareas personales.

---

## 1. ¿Qué es Taskily?

Taskily es una aplicación móvil desarrollada con Kotlin que permite a los usuarios organizar sus actividades y administrar sus tareas de manera sencilla.

La aplicación cuenta con herramientas para crear, editar, eliminar, ordenar y clasificar tareas, así como consultar estadísticas sobre el progreso realizado.

También permite iniciar sesión mediante una cuenta de Google y almacenar las tareas localmente en el dispositivo mediante archivos JSON.

## 2. ¿Por qué se desarrolló?

Taskily surge de la necesidad de contar con una herramienta que facilite la organización de actividades y responsabilidades del día a día.

Su propósito es ayudar a los usuarios a mantener un mejor control de sus pendientes, identificar actividades importantes y dar seguimiento a las tareas completadas.

Además, el proyecto busca aplicar conocimientos de desarrollo de aplicaciones móviles, almacenamiento local de información, autenticación de usuarios, integración de servicios y automatización de procesos de desarrollo.

## 3. ¿Cómo funciona?

Taskily ofrece diferentes funcionalidades para facilitar la administración de tareas.

### Gestión de tareas

- Crear nuevas tareas.
- Editar tareas existentes.
- Eliminar tareas.
- Marcar tareas como completadas.
- Cambiar tareas al estado pendiente.

### Sistema de favoritos

- Marcar tareas como favoritas.
- Identificar fácilmente las tareas importantes.
- Filtrar la lista para mostrar únicamente las tareas favoritas.

### Ordenamiento de tareas

La aplicación permite organizar las tareas mediante diferentes criterios:

- Nombre de A-Z.
- Nombre de Z-A.
- Fecha más antigua.
- Fecha más reciente.

### Estadísticas

Taskily permite consultar estadísticas sobre el progreso y las tareas del usuario en diferentes periodos:

- Estadísticas semanales.
- Estadísticas mensuales.
- Estadísticas anuales.

### Inicio de sesión

- Inicio de sesión mediante una cuenta de Google.
- Autenticación de usuarios mediante Firebase Authentication.

### Almacenamiento de tareas

Las tareas se almacenan localmente en el dispositivo Android mediante un archivo JSON llamado `tareas.json`.

La aplicación utiliza las clases `JSONArray` y `JSONObject` para convertir los objetos de Kotlin a formato JSON y recuperar la información almacenada.

---

## 4. Stack tecnológico

Las tecnologías y herramientas utilizadas para el desarrollo de Taskily son:

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal de programación |
| Android Studio | Entorno de desarrollo |
| JSON | Formato de almacenamiento local de tareas |
| org.json | Lectura y escritura de información JSON |
| Firebase Authentication | Autenticación de usuarios |
| Google Sign-In | Inicio de sesión mediante Google |
| Gradle | Automatización de compilación y gestión de dependencias |
| Git | Control de versiones |
| GitHub | Alojamiento del código fuente |
| GitHub Actions | Automatización de compilaciones y releases |

---

## 5. ¿Cómo desarrollar?

Para trabajar con el proyecto es necesario contar con las siguientes herramientas:

- Android Studio.
- JDK 17.
- Android SDK.
- Git.
- Acceso al repositorio de GitHub.

### Clonar el repositorio

Ejecutar el siguiente comando en una terminal:

```bash
git clone https://github.com/Sapsara64/TaskilyApp.git
```

### Abrir el proyecto

1. Abrir Android Studio.
2. Seleccionar la opción **Open**.
3. Buscar la carpeta donde se clonó el proyecto.
4. Abrir el proyecto Taskily.
5. Esperar a que Gradle sincronice las dependencias.
6. Verificar la configuración de Firebase necesaria para la autenticación.
7. Seleccionar un emulador o dispositivo Android.
8. Ejecutar la aplicación.

### Compilar la aplicación manualmente

Para generar un APK de depuración desde la terminal de Android Studio, ejecutar:

```bash
./gradlew assembleDebug
```

El archivo APK generado se encontrará en:

```text
app/build/outputs/apk/debug/
```

---

## 6. ¿Cómo instalar?

Para instalar Taskily en un dispositivo Android:

1. Entrar al repositorio de GitHub.
2. Acceder a la sección **Releases**.
3. Seleccionar la versión más reciente.
4. Descargar el archivo APK adjunto.
5. Abrir el archivo descargado desde el dispositivo Android.
6. Permitir la instalación desde esa fuente si el sistema lo solicita.
7. Finalizar la instalación.
8. Abrir Taskily e iniciar sesión mediante Google.

**Repositorio:** https://github.com/Sapsara64/TaskilyApp

---

## 7. Workflow y releases automáticos

El proyecto utiliza **GitHub Actions** para automatizar el proceso de compilación y publicación de nuevas versiones de la aplicación.

El archivo de configuración del Workflow se encuentra en:

```text
.github/workflows/android.yml
```

### ¿Cómo funciona?

Cada vez que se realiza un `push` a la rama principal `master`, GitHub Actions ejecuta automáticamente el siguiente proceso:

1. Descarga el código fuente del repositorio.
2. Configura el entorno de Java.
3. Configura Gradle.
4. Compila la aplicación Android.
5. Genera el archivo APK.
6. Guarda el APK como artefacto de GitHub Actions.
7. Crea un Release automático en GitHub.
8. Adjunta el APK al Release para permitir su descarga.

El Workflow también puede ejecutarse manualmente desde la sección **Actions** de GitHub.

### Versionado automático

Los Releases utilizan etiquetas generadas automáticamente mediante el número de ejecución del Workflow.

El formato utilizado es:

```text
v1.0.NUMERO_DE_EJECUCION
```

Esto permite identificar las diferentes versiones generadas automáticamente del proyecto.

### ¿Dónde consultar los Releases?

Los usuarios pueden consultar y descargar las versiones disponibles desde:

https://github.com/Sapsara64/TaskilyApp/releases

---

## 8. Estructura del proyecto

La estructura general del repositorio es la siguiente:

```text
TaskilyApp/
│
├── .github/
│   └── workflows/
│       └── android.yml
│
├── app/
│   └── src/
│
├── gradle/
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
│
└── README.md
```

---

## 9. Repositorio

**Nombre del proyecto:** Taskily

**Plataforma:** Android

**Lenguaje:** Kotlin

**Rama principal:** master

**Repositorio de GitHub:**

https://github.com/Sapsara64/TaskilyApp

---

## 10. Autoría

Proyecto académico desarrollado por la estudiante Herminia Saraí Salinas Aguilar como parte de una actividad de desarrollo de aplicaciones móviles.
**Tecnologías principales:** Kotlin, Android Studio, Firebase y GitHub Actions.
