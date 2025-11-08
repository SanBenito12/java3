pipeline {
    agent any
    tools {
        jdk 'jdk17'
    }
    options {
        timestamps()
    }
    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }
        stage('Build') {
            steps {
                sh './build.sh'
            }
        }
        stage('Unit Tests') {
            steps {
                sh './test.sh'
            }
        }
        stage('Smoke Test (--demo)') {
            steps {
                sh './ci-smoke-test.sh'
            }
        }
        stage('Publicar artefactos') {
            steps {
                archiveArtifacts artifacts: 'maybe-i-planner.jar,out/**/*.class', fingerprint: true
            }
        }
    }
    post {
        success {
            echo 'Maybe-I Planner listo para revisión.'
        }
        failure {
            echo 'Build fallida: revisa los logs en Jenkins.'
        }
    }
}
