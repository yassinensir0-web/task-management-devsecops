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

                dependencyCheck(
                    odcInstallation: 'Dependency-Check',
                    additionalArguments: '--scan . --format XML --out dependency-check-report'
                )

                dependencyCheckPublisher(
                    pattern: 'dependency-check-report/dependency-check-report.xml',
                    skipNoReportFiles: true
                )
            }
        }

    }
}
