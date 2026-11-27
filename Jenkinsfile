pipeline {
    agent any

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

        stage('Dependency Check') {
            steps {
                echo 'Scanning project dependencies...'

                withCredentials([
                    string(credentialsId: 'nvd-api-key', variable: 'NVD_API_KEY')
                ]) {
                    sh '''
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
                }
            }
        }
    }
}
