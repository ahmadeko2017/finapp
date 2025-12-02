pipeline {
  agent any
  options {
    ansiColor('xterm')
    timestamps()
  }

  parameters {
    string(name: 'REGISTRY_HOST', defaultValue: 'gitlab.local:5050', description: 'Container registry host (e.g., gitlab.local:5050)')
    string(name: 'REGISTRY_REPO', defaultValue: 'root/finapp', description: 'Container registry path (namespace/project)')
    string(name: 'IMAGE_TAG', defaultValue: '', description: 'Override image tag (defaults to commit hash)')
    booleanParam(name: 'SKIP_TESTS', defaultValue: false, description: 'Skip backend/frontend tests')
  }

  environment {
    REGISTRY_HOST  = "${params.REGISTRY_HOST ?: 'gitlab.local:5050'}"
    REGISTRY_REPO  = "${params.REGISTRY_REPO ?: 'root/finapp'}"
    IMAGE_TAG      = "${params.IMAGE_TAG?.trim() ? params.IMAGE_TAG.trim() : (env.GIT_COMMIT ?: 'latest')}"
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Backend: Test & Package') {
      steps {
        dir('backend') {
          script {
            if (params.SKIP_TESTS) {
              sh 'mvn -B -DskipTests package'
            } else {
              sh 'mvn -B test'
              sh 'mvn -B -DskipTests package'
            }
          }
        }
      }
    }

    stage('Frontend: Test & Build') {
      steps {
        dir('frontend') {
          sh 'npm ci'
          script {
            if (!params.SKIP_TESTS) {
              sh 'npm test'
            }
          }
          sh 'npm run build'
        }
      }
    }

    stage('Docker Build & Push') {
      when {
        expression { fileExists('/usr/bin/docker') || fileExists('/usr/local/bin/docker') }
      }
      steps {
        script {
          def registryHost   = env.REGISTRY_HOST
          def registryRepo   = env.REGISTRY_REPO
          def backendImage   = "${registryHost}/${registryRepo}/backend"
          def frontendImage  = "${registryHost}/${registryRepo}/frontend"
          def tag            = env.IMAGE_TAG

          withCredentials([usernamePassword(credentialsId: 'gitlab-registry', usernameVariable: 'REG_USER', passwordVariable: 'REG_PASS')]) {
            sh """
              echo "$REG_PASS" | docker login -u "$REG_USER" "${registryHost}" --password-stdin
              docker build -t "${backendImage}:${tag}" backend
              docker build -t "${frontendImage}:${tag}" frontend
              docker push "${backendImage}:${tag}"
              docker push "${frontendImage}:${tag}"
              docker tag "${backendImage}:${tag}" "${backendImage}:latest"
              docker tag "${frontendImage}:${tag}" "${frontendImage}:latest"
              docker push "${backendImage}:latest"
              docker push "${frontendImage}:latest"
            """
          }
        }
      }
    }
  }

  post {
    always {
      cleanWs()
    }
  }
}
