# Maybe-I Planner (Construcción 3)

Proyecto Java sencillo para practicar la materia de Construcción: administra un mini plan semanal y sirve como base para experimentar con pipelines en Jenkins o GitHub Actions.

## 1. Requisitos

- Java 17 (probado con la versión incluida en /usr/bin/javac).
- Bash para ejecutar los scripts (`build.sh`, `run.sh`, `test.sh`, `ci-smoke-test.sh`).

## 2. Estructura del proyecto

```
Construccion3/
├── .github/workflows/ci.yml        # Workflow equivalente en GitHub Actions
├── Jenkinsfile                     # Pipeline declarativo listo para Jenkins
├── build.sh                        # Compila y genera maybe-i-planner.jar
├── ci-smoke-test.sh                # Ejecuta la app en modo demo para CI
├── run.sh                          # Lanza la aplicación usando el JAR generado
├── test.sh                         # Compila y ejecuta las pruebas automáticas
├── src/
│   └── com/ilove/construccion/
│       ├── Main.java               # CLI Maybe-I Planner
│       ├── model/Task.java         # Entidad de tarea semanal
│       └── service/WeeklyPlanner.java # Lógica de negocio
├── test/
│   └── com/ilove/construccion/test/WeeklyPlannerTest.java # Suite mínima sin dependencias
├── maybe-i-planner.jar             # JAR ejecutable (se genera con build.sh)
└── out/                            # Salida compilada (ignorada en git)
```

## 3. Cómo ejecutar

```bash
# Compilar y generar el JAR
./build.sh

# Usar la app (modo interactivo)
./run.sh

# Ejecutar el modo demo sin interacción
./run.sh --demo

# Correr la suite de pruebas automatizadas
./test.sh

# Ejecutar el JAR directamente (opcional)
java -jar maybe-i-planner.jar --demo
```

El modo interactivo permite agregar tareas, marcarlas como completadas y ver un resumen semanal. El modo demo crea tres tareas predefinidas para verificar que todo funciona y se usa también en CI.

## 4. Pipeline en Jenkins (Construcción 3.1)

### Paso a paso

1. **Checkout:** Jenkins clona el repositorio (`checkout scm`).
2. **Configurar JDK 17:** El bloque `tools { jdk 'jdk17' }` asegura que se use la versión configurada en Jenkins.
3. **Compilación + JAR:** `./build.sh` compila las fuentes en `out/` y empaqueta `maybe-i-planner.jar`.
4. **Pruebas unitarias:** `./test.sh` compila `test/` y ejecuta `WeeklyPlannerTest`.
5. **Smoke test:** `./ci-smoke-test.sh` ejecuta el JAR con `--demo` para validar el flujo completo.
6. **Publicación:** `archiveArtifacts` guarda las clases y el JAR como evidencia.
7. **Post-condiciones:** Mensajes simples en `post { success/failure }` dejan trazabilidad en la consola.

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
[Pruebas ./test.sh]
      |
      v
[Smoke test ./ci-smoke-test.sh]
      |
      v
[ArchiveArtifacts -> maybe-i-planner.jar y out/**/*.class]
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
        stage('Unit Tests') { steps { sh './test.sh' } }
        stage('Smoke Test (--demo)') { steps { sh './ci-smoke-test.sh' } }
        stage('Publicar artefactos') { steps { archiveArtifacts artifacts: 'maybe-i-planner.jar,out/**/*.class', fingerprint: true } }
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
4. `./test.sh`.
5. `./ci-smoke-test.sh`.
6. `actions/upload-artifact@v4` apuntando a `out/` y `maybe-i-planner.jar`.

La lógica es idéntica al Jenkinsfile: checkout → preparar JDK → compilar → probar → ejecutar la demo automática → subir artefactos como `maybe-i-classes`.

## 5. Siguientes pasos sugeridos

- Migrar la suite de pruebas minimalista a JUnit 5 y habilitar reportes XML.
- Generar métricas de cobertura (JaCoCo) e incorporarlas al pipeline.
- Persistir el plan semanal en un archivo JSON/CSV para mantener el estado entre ejecuciones.
- Añadir badges de estado de Jenkins/GitHub Actions en este README.
