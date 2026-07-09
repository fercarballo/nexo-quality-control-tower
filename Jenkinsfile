// Pipeline — Jenkins (declarative). La ejecución real corre en GitHub Actions.
pipeline {
  agent { docker { image 'maven:3.9-eclipse-temurin-21' } }

  parameters {
    booleanParam(name: 'PUBLISH_TO_XRAY', defaultValue: false,
                 description: 'Publicar los resultados en Jira/Xray Cloud (requiere credenciales).')
  }

  options { timestamps(); timeout(time: 20, unit: 'MINUTES') }

  stages {
    stage('Pruebas') {
      steps { sh 'mvn -B test' }
      post { always { junit 'target/surefire-reports/*.xml' } }
    }

    stage('Torre de control (modo simulado)') {
      steps {
        // Se espera exit 1 si hay requisitos sin cobertura: no debe tumbar el build de demo.
        sh 'mvn -B -q exec:java -Dexec.args="src/test/resources/fixtures" || true'
        archiveArtifacts artifacts: 'target/quality-report.md,target/xray-payload.json', allowEmptyArchive: true
      }
    }

    stage('Publicar en Xray') {
      when { expression { return params.PUBLISH_TO_XRAY } }
      environment {
        XRAY_MODE = 'cloud'
        XRAY_CLIENT_ID = credentials('xray-client-id')
        XRAY_CLIENT_SECRET = credentials('xray-client-secret')
      }
      steps { sh 'mvn -B -q exec:java -Dexec.args="target/surefire-reports"' }
    }
  }
}
