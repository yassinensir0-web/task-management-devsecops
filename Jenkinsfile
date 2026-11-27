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
    }
}
