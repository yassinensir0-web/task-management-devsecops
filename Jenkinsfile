
pipeline {
    agent any

    environment {
        DOCKER_IMAGE = 'yassinens/taskmanager:2.0'
    }

    stages {

        stage('Build and Test') {
            steps {
                echo 'Building the Spring Boot application...'
                sh './mvnw clean verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarCloud Analysis') {
            steps {
                echo 'Analyzing code with SonarCloud...'

                withSonarQubeEnv('SonarCloud') {
                    sh '''
                        ./mvnw org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                        -Dsonar.projectKey=yassinensir0-web_task-management-devsecops \
                        -Dsonar.organization=yassinensir0-web
                    '''
                }
            }
        }

        stage('Dependency Check') {
            steps {
                echo 'Scanning project dependencies...'

                withCredentials([
                    string(credentialsId: 'nvd-api-key', variable: 'NVD_API_KEY')
                ]) {
                    sh '''
                        export JAVA_OPTS="-Xmx1024m"

                        /var/lib/jenkins/tools/org.jenkinsci.plugins.DependencyCheck.tools.DependencyCheckInstallation/Dependency-Check/dependency-check/bin/dependency-check.sh \
                        --project "Task Management API" \
                        --scan . \
                        --format XML \
                        --out dependency-check-report \
                        --data /var/lib/jenkins/.dependency-check \
                        --nvdApiKey "$NVD_API_KEY"
                    '''
                }
            }
            post {
                always {
                    dependencyCheckPublisher(
                        pattern: 'dependency-check-report/dependency-check-report.xml',
                        skipNoReportFiles: true
                    )

                    archiveArtifacts(
                        artifacts: 'dependency-check-report/dependency-check-report.xml',
                        allowEmptyArchive: true,
                        fingerprint: true
                    )
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image...'
                sh 'docker build -t $DOCKER_IMAGE .'
            }
        }

        stage('Trivy Security Scan') {
            steps {
                echo 'Scanning Docker image for vulnerabilities...'

                sh '''
                    trivy image \
                    --timeout 15m \
                    --format json \
                    --output trivy-report.json \
                    --severity HIGH,CRITICAL \
                    --exit-code 1 \
                    $DOCKER_IMAGE
                '''
            }
            post {
                always {
                    archiveArtifacts(
                        artifacts: 'trivy-report.json',
                        allowEmptyArchive: true,
                        fingerprint: true
                    )
                }
            }
        }

        stage('Docker Hub Push') {
            steps {
                echo 'Publishing secure Docker image...'

                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub-credentials',
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {
                    sh '''
                        echo "$DOCKER_PASSWORD" | docker login \
                        -u "$DOCKER_USER" --password-stdin

                        docker push $DOCKER_IMAGE

                        docker logout
                    '''
                }
            }
        }
	stage('OWASP ZAP DAST') {
            steps {
                echo 'Running OWASP ZAP baseline security scan...'

                sh '''
                    mkdir -p zap-reports
                    chmod 777 zap-reports
                    docker run --rm \
                    --network host \
                    -v "$(pwd)/zap-reports:/zap/wrk/:rw" \
                    ghcr.io/zaproxy/zaproxy:stable \
                    zap-baseline.py \
                    -I \
                    -t "http://192.168.49.2:30082/api/tasks" \
                    -r zap-report.html \
                    -J zap-report.json
                '''
            }

            post {
                always {
                    archiveArtifacts(
                        artifacts: 'zap-reports/zap-report.html,zap-reports/zap-report.json',
                        allowEmptyArchive: true,
                        fingerprint: true
                    )
                }
            }
        }
    }
}

