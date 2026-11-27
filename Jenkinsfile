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
                    dependencyCheck(
                        odcInstallation: 'Dependency-Check',
                        additionalArguments: "--scan . --format XML --out dependency-check-report --nvdApiKey ${env.NVD_API_KEY}"
                    )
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
