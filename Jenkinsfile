pipeline {
    agent any

    environment {
        APP_NAME = "jenkins-maven-demo"
        DEPLOY_PATH = "/opt/deployments"
    }

    stages {

        stage('CleanWorkspace') {
            steps {
                cleanWs()
            }
        }

        stage('Checkout Source Code') {
            steps {
                script {
                    echo 'Checking out source code...'
                    def scmVars = checkout scm
                    env.GIT_COMMIT = scmVars.GIT_COMMIT
                    env.GIT_BRANCH = scmVars.GIT_BRANCH
                    env.GIT_COMMIT_MSG = sh(
                        script: 'git log -1 --pretty=%B',
                        returnStdout: true
                    ).trim()
                    echo "Branch: ${env.GIT_BRANCH}"
                    echo "Commit: ${env.GIT_COMMIT_MSG}"
                }
            }
        }

        stage('Build Artifacts') {
            steps {
                script {
                    echo 'Building with Maven...'
                    sh 'mvn clean package -DskipTests=true'
                    echo 'Build complete!'
                }
            }
        }

        stage('Run Tests') {
            steps {
                script {
                    echo 'Running unit tests...'
                    sh 'mvn test'
                }
            }
        }

        stage('ZIP Artifacts') {
            steps {
                script {
                    echo 'Zipping build artifacts...'
                    sh """
                        mkdir -p archive
                        cp target/*.war archive/ 2>/dev/null || true
                        cp target/*.jar archive/ 2>/dev/null || true
                        cd archive
                        zip -r ../\${APP_NAME}_\${BUILD_NUMBER}.zip .
                    """
                    echo 'ZIP created!'
                }
            }
        }

        stage('Deploy to Server') {
            steps {
                script {
                    echo 'Deploying to server...'
                    sh """
                        sudo mkdir -p \${DEPLOY_PATH}
                        sudo cp \${APP_NAME}_\${BUILD_NUMBER}.zip \${DEPLOY_PATH}/
                        cd \${DEPLOY_PATH}
                        sudo unzip -o \${APP_NAME}_\${BUILD_NUMBER}.zip -d build_\${BUILD_NUMBER}
                        echo "Deployed successfully!"
                        ls -lh \${DEPLOY_PATH}/
                    """
                }
            }
        }

        stage('CleanWorkspace Post Build') {
            steps {
                cleanWs()
            }
        }
    }

    post {
        success {
            echo "BUILD SUCCESS - ${env.JOB_NAME} #${env.BUILD_NUMBER}"
        }
        failure {
            echo "BUILD FAILED - ${env.JOB_NAME} #${env.BUILD_NUMBER}"
        }
    }
}
