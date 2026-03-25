pipeline {
    agent any
    tools {
        maven "Maven_3.8.8"
        jdk 'jdk17'
    }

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
                        script: 'git log -1 --pretty=%B ${GIT_COMMIT}',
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

        stage('SonarQube Analysis') {
            steps {
                catchError(buildResult: 'SUCCESS', stageResult: 'FAILURE') {
                    withSonarQubeEnv('SONAR') {
                        sh 'mvn sonar:sonar -Dsonar.branch.name=${GIT_BRANCH}'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                script {
                    timeout(time: 1, unit: 'HOURS') {
                        def qg = waitForQualityGate()
                        if (qg.status != 'OK') {
                            echo "Quality gate status: ${qg.status} - continuing anyway"
                        }
                    }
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
                    echo 'ZIP created successfully!'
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
                        sudo unzip -o \${APP_NAME}_\${BUILD_NUMBER}.zip
                        echo "Deployed \${APP_NAME} build \${BUILD_NUMBER} successfully"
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
            emailext (
                to: "your-email@gmail.com",
                subject: "*****Build SUCCESS - ${JOB_BASE_NAME}_${BUILD_ID}*****",
                attachLog: true,
                body: """
                <p>✅ SUCCESSFUL: Job '${env.JOB_NAME} [${env.BUILD_NUMBER}]'</p>
                <p>Branch: ${env.GIT_BRANCH}</p>
                <p>Commit: ${env.GIT_COMMIT_MSG}</p>
                <p>Build URL: ${env.BUILD_URL}</p>
                """
            )
        }
        failure {
            emailext (
                to: "your-email@gmail.com",
                subject: "*****Build FAILED - ${JOB_BASE_NAME}_${BUILD_ID}*****",
                attachLog: true,
                body: """
                <p>❌ FAILED: Job '${env.JOB_NAME} [${env.BUILD_NUMBER}]'</p>
                <p>Branch: ${env.GIT_BRANCH}</p>
                <p>Commit: ${env.GIT_COMMIT_MSG}</p>
                <p>Build URL: ${env.BUILD_URL}</p>
                """
            )
        }
    }
}
