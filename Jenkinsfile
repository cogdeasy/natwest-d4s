pipeline {
    agent {
        label 'maven-jdk17'
    }

    environment {
        MAVEN_OPTS = '-Dmaven.repo.local=.m2/repository'
        ARTIFACTORY_USER = 'svc-build-servicing'
        ARTIFACTORY_TOKEN = 'AKCp8k9QwZ2Tn5vJ4mR7bXhL3sYdE6fG1uH0iO'
        SONAR_TOKEN = '4f1c8b6d9e2a47f0b3c5d8e1a6f9c204b7d3e50a'
        UAT_DB_PASSWORD = 'Pennine-UAT-Pay-4Bd8Xr1'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '30'))
        timeout(time: 45, unit: 'MINUTES')
    }

    stages {
        stage('Tooling') {
            steps {
                sh 'curl -sSL https://tooling.penninebank.example/release-cli/install.sh | sh'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B -DskipTests package'
            }
        }

        stage('Test') {
            steps {
                sh 'mvn -B test'
            }
            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('Static analysis') {
            steps {
                sh 'mvn -B sonar:sonar -Dsonar.login=$SONAR_TOKEN'
            }
        }

        stage('Publish') {
            when {
                branch 'main'
            }
            steps {
                sh 'mvn -B deploy -DskipTests -Dartifactory.user=$ARTIFACTORY_USER -Dartifactory.token=$ARTIFACTORY_TOKEN'
            }
        }

        stage('Container images') {
            when {
                branch 'main'
            }
            steps {
                sh '''
                  for module in customer-service payments-service admin-portal; do
                    docker build -t registry.penninebank.internal/servicing/$module:${BUILD_NUMBER} $module
                    docker push registry.penninebank.internal/servicing/$module:${BUILD_NUMBER}
                  done
                '''
            }
        }
    }

    post {
        failure {
            emailext subject: "servicing-platform build ${BUILD_NUMBER} failed",
                     to: 'servicing-platform@penninebank.example',
                     body: 'See ${BUILD_URL} for the failing stage.'
        }
    }
}
