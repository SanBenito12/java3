# Maybe-I Planner (Construcción 3)

Proyecto Java sencillo para practicar la materia de Construcción: administra un mini plan semanal y sirve como base para experimentar con pipelines en Jenkins o GitHub Actions.

## 1. Requisitos

- Java 17 (probado con la versión incluida en /usr/bin/javac).
- Bash para ejecutar los scripts (`build.sh`, `run.sh`, `ci-smoke-test.sh`).

## 2. Estructura del proyecto

```
Construccion3/
├── Jenkinsfile                 # Pipeline declarativo listo para Jenkins
├── build.sh                    # Compila todas las clases Java en la carpeta out/
├── ci-smoke-test.sh            # Ejecuta la app en modo demo para CI
├── run.sh                      # Lanza la aplicación en modo interactivo o demo
├── src/
│   └── com/ilove/construccion/
│       ├── Main.java           # CLI Maybe-I Planner
│       ├── model/Task.java     # Entidad de tarea semanal
│       └── service/WeeklyPlanner.java # Lógica de negocio
└── out/                        # Salida compilada (ignoraba en git)
```

## 3. Cómo ejecutar

```bash
# Compilar
./build.sh

# Usar la app (modo interactivo)
./run.sh

# Ejecutar el modo demo (ideal para CI o para ver resultados rápidos)
./run.sh --demo
```

El modo interactivo permite agregar tareas, marcarlas como completadas y ver un resumen semanal. El modo demo crea tres tareas predefinidas para verificar que todo funciona.

## 4. Pipeline en Jenkins (Construcción 3.1)

### Paso a paso

1. **Checkout:** Jenkins clona el repositorio (`checkout scm`).
2. **Configurar JDK 17:** El bloque `tools { jdk 'jdk17' }` asegura que se use la versión configurada en Jenkins.
3. **Compilación:** `./build.sh` compila las fuentes y coloca las clases en `out/`.
4. **Pruebas / Smoke test:** `./ci-smoke-test.sh` ejecuta la app con `--demo` y valida que el flujo básico no falle.
5. **Publicación:** `archiveArtifacts` guarda las clases compiladas para consulta o despliegue posterior.
6. **Post-condiciones:** Mensajes simples en `post { success/failure }` dejan trazabilidad en la consola.

### Diagrama rápido

```
[Webhook/Timer]
      |
      v
[Checkout código]
      |
      v
[Configurar JDK 17]
      |
      v
[Ejecutar ./build.sh]
      |
      v
[Smoke test ./ci-smoke-test.sh]
      |
      v
[ArchiveArtifacts -> out/**/*.class]
      |
      v
[Notificación en consola]
```

### Jenkinsfile incluido

El archivo [`Jenkinsfile`](Jenkinsfile) ya contiene este pipeline declarativo:

```groovy
pipeline {
    agent any
    tools { jdk 'jdk17' }
    stages {
        stage('Checkout') { steps { checkout scm } }
        stage('Build') { steps { sh './build.sh' } }
        stage('Smoke Test (--demo)') { steps { sh './ci-smoke-test.sh' } }
        stage('Publicar artefactos') { steps { archiveArtifacts artifacts: 'out/**/*.class', fingerprint: true } }
    }
    post {
        success { echo 'Maybe-I Planner listo para revisión.' }
        failure { echo 'Build fallida: revisa los logs en Jenkins.' }
    }
}
```

Configura un **JDK** llamado `jdk17` en *Manage Jenkins → Global Tool Configuration* y el pipeline estará listo para usarse.

### ¿Y en GitHub Actions?

Ya quedó listo un flujo equivalente en `.github/workflows/ci.yml` con los mismos pasos:

1. `actions/checkout@v4`.
2. `actions/setup-java@v4` con `distribution: temurin` y `java-version: 17`.
3. `./build.sh`.
4. `./ci-smoke-test.sh`.
5. `actions/upload-artifact@v4` apuntando a `out/`.

La lógica es idéntica al Jenkinsfile: checkout → preparar JDK → compilar → ejecutar la demo automática → subir artefactos como `maybe-i-classes`.

## 5. Siguientes pasos sugeridos

- Añadir pruebas unitarias con JUnit 5 y conectarlas al pipeline.
- Empaquetar la app como archivo JAR ejecutable.
- Crear un workflow de GitHub Actions real y habilitar badges de estado.
