pipeline {
  agent any

  environment {
    APP_NAME = 'devops-demo-app'
    DOCKER_IMAGE = "${env.APP_NAME}:${env.BUILD_NUMBER}"
  }

  stages {
    stage('Checkout') {
      steps {
        checkout scm
      }
    }

    stage('Build') {
      steps {
        // compile but skip tests here (we'll run tests explicitly)
        // compile only; we'll run verify later to trigger the antrun copy step
        bat 'mvn -DskipTests=true clean compile'
      }
    }

    stage('Unit Test') {
      steps {
        bat 'mvn test'
      }
    }

    stage('Package') {
      steps {
        // Run verify so the antrun plugin (which copies shaded jar to target/app.jar) executes
        bat 'mvn -DskipTests=true verify'
      }
    }

    stage('SonarQube') {
      when {
        expression { return env.SONAR_HOST_URL != null && env.SONAR_HOST_URL.trim() != '' }
      }
      steps {
        // This requires SonarQube plugin configured in Jenkins (optional)
        withSonarQubeEnv('SonarQube') {
          bat 'mvn sonar:sonar'
        }
      }
    }

    stage('Docker Build') {
      steps {
        // fail early if the expected jar is missing and clean up any previous container/image
        bat '''
if not exist target\app.jar (
  echo ERROR: target\app.jar not found
  exit /b 1
)

echo Cleaning up previous container if present...
for /f "tokens=*" %%i in ('docker ps -a -q -f name=%APP_NAME%') do (
  echo Removing container %%i
  docker rm -f %%i || echo Failed to remove container %%i
)

echo Cleaning up previous image with same tag if present...
for /f "tokens=*" %%i in ('docker images -q %APP_NAME%:%BUILD_NUMBER%') do (
  echo Removing image %%i
  docker rmi -f %%i || echo Failed to remove image %%i
)

echo target contents:
dir target

echo Building docker image %APP_NAME%:%BUILD_NUMBER%
docker build -t %APP_NAME%:%BUILD_NUMBER% .
'''
      }
    }

    stage('Post-Deploy Cleanup') {
      steps {
        // optional: remove dangling images to free disk space
        bat '''
echo Pruning dangling images (this removes unused images)
docker image prune -f || echo prune failed
'''
      }
    }

    stage('Deploy') {
      steps {
        // remove previous container if exists, then run the new image
        bat "if (docker ps -a -q -f name=%APP_NAME%) (docker rm -f %APP_NAME%)"
        bat "docker run -d --name %APP_NAME% -p 8080:8080 %APP_NAME%:%BUILD_NUMBER%"
        bat 'echo Deployed. Visit http://<JENKINS_AGENT_HOST>:8080/'
      }
    }
  }

  post {
    always {
      echo 'Pipeline finished'
    }
  }
}
