# Task Management API — DevSecOps Project

## 1. Project Overview

This project implements a Task Management REST API using Spring Boot and demonstrates the integration of DevSecOps practices throughout the software development lifecycle.

The application provides basic task management operations, while the delivery pipeline automates building, testing, code analysis, vulnerability scanning, Docker image creation, and image publication.

## 2. Technologies Used

| Category | Technology |
|---|---|
| Programming language | Java 21 |
| Backend framework | Spring Boot 4.0.10 |
| Build tool | Maven |
| Version control | Git and GitHub |
| Containerization | Docker |
| Container registry | Docker Hub |
| Orchestration | Kubernetes with Minikube |
| CI/CD | Jenkins |
| Code quality | SonarCloud |
| Dependency scanning | OWASP Dependency-Check |
| Container scanning | Trivy |
| Dynamic security testing | OWASP ZAP |

## 3. Application Architecture

The application follows a layered architecture:

- **Entity:** Represents the Task data model.
- **Repository:** Manages task storage.
- **Service:** Implements task management business logic.
- **Controller:** Exposes REST API endpoints.

### Project structure

```text
task-management-devsecops/
├── src/
│   ├── main/
│   │   ├── java/com/devsecops/taskmanager/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── TaskmanagerApplication.java
│   │   └── resources/
│   └── test/
├── k8s/
│   ├── deployment.yaml
│   └── service.yaml
├── zap-reports/
├── Dockerfile
├── Jenkinsfile
├── pom.xml
└── README.md
```

### Data storage

The current repository uses in-memory storage with an ArrayList. Task data is therefore not persistent and is lost when the application restarts.

## 4. REST API Endpoints

Base URL: `http://localhost:8082`

| HTTP Method | Endpoint | Description |
|---|---|---|
| GET | `/api/tasks` | Retrieve all tasks |
| GET | `/api/tasks/{id}` | Retrieve a task by ID |
| POST | `/api/tasks` | Create a task |
| PUT | `/api/tasks/{id}` | Update a task |
| DELETE | `/api/tasks/{id}` | Delete a task |

### Example: Create a task

Request:

```http
POST /api/tasks
Content-Type: application/json
```

Body:

```json
{
  "title": "Complete DevSecOps project",
  "description": "Finish the project documentation",
  "completed": false
}
```

## 5. Installation and Local Execution

### Prerequisites

- Java 21
- Git
- Docker
- Maven (optional when using the Maven Wrapper)

### Clone the repository

```bash
git clone https://github.com/yassinensir0-web/task-management-devsecops.git

cd task-management-devsecops
```

### Run tests and build the application

```bash
./mvnw clean verify
```

### Start the application

```bash
./mvnw spring-boot:run
```

The API is available at:

`http://localhost:8082/api/tasks`

## 6. Docker

The project uses a multi-stage Dockerfile:

1. Builds the application using Maven and Java 21.
2. Copies the generated JAR into a lightweight Java runtime image.
3. Exposes port 8082.
4. Starts the Spring Boot application.

### Build the image

```bash
docker build -t yassinens/taskmanager:2.0 .
```

### Run the container

```bash
docker run -p 8082:8082 yassinens/taskmanager:2.0
```

### Docker Hub

Image repository:

https://hub.docker.com/r/yassinens/taskmanager

Published image:

`yassinens/taskmanager:2.0`

## 7. Kubernetes Deployment

The application is deployed to a local Kubernetes cluster using Minikube.

### Start Minikube

```bash
minikube start --driver=docker --memory=2048mb
```

### Apply Kubernetes manifests

```bash
kubectl apply -f k8s/deployment.yaml

kubectl apply -f k8s/service.yaml
```

### Verify deployment

```bash
kubectl get deployments

kubectl get pods

kubectl get services
```

### Access the API

The Kubernetes Service uses NodePort `30082`.

```bash
minikube ip
```

Then access:

`http://MINIKUBE_IP:30082/api/tasks`

Replace `MINIKUBE_IP` with the address returned by the command.

### Kubernetes configuration

- Deployment name: `taskmanager`
- Replicas: 1
- Container port: 8082
- Service type: NodePort
- NodePort: 30082
- Readiness and liveness HTTP probes
- CPU and memory requests and limits

## 8. Jenkins CI/CD Pipeline

Jenkins automates the project's build, testing, analysis, security scanning, and Docker image publication.

The pipeline contains seven stages:

| Stage | Purpose |
|---|---|
| Build and Test | Builds the application and executes unit tests |
| SonarCloud Analysis | Analyzes source code quality |
| Dependency Check | Detects known vulnerabilities in dependencies |
| Docker Build | Builds the Docker image |
| Trivy Security Scan | Scans the Docker image for HIGH and CRITICAL vulnerabilities |
| Docker Hub Push | Publishes the image to Docker Hub |
| OWASP ZAP DAST | Runs a baseline security scan against the deployed API |

### Jenkins credentials

The pipeline uses Jenkins Credentials to store sensitive authentication information:

- `dockerhub-credentials`
- `nvd-api-key`
- `sonarcloud-token`

Sensitive values should never be committed to the Git repository.

### Pipeline execution

The Jenkins pipeline is defined in the `Jenkinsfile` and is configured to retrieve the project from GitHub.

Kubernetes deployment is performed separately using the Kubernetes manifests and kubectl.

**Important:** The OWASP ZAP stage targets `http://192.168.49.2:30082/api/tasks`. Minikube must be running and this IP address must be checked with `minikube ip`. If it changes, update the target in the Jenkinsfile.

## 9. Security Testing and Results

### SonarCloud

SonarCloud was integrated to analyze source code quality.

- Analysis successfully completed.
- Quality Gate passed.

### OWASP Dependency-Check

Dependency-Check was integrated to identify known vulnerabilities in project dependencies.

The generated XML report is published and archived by Jenkins.

### Trivy

Trivy scans the Docker image for vulnerabilities.

For the latest image version `2.0`:

- No HIGH vulnerabilities were detected.
- No CRITICAL vulnerabilities were detected.
- Some MEDIUM and LOW findings remain in the base operating system image.
- One MEDIUM finding was reported for the `pebble` component.

The pipeline is configured to fail the Trivy stage when HIGH or CRITICAL vulnerabilities are detected.

### OWASP ZAP

OWASP ZAP performs a baseline dynamic security scan against the running API.

Latest recorded scan:

- 65 PASS
- 3 WARN
- 0 FAIL

The warnings included missing security headers and cache-related recommendations.

The `-I` option allows the baseline scan to continue despite warnings. These warnings should still be reviewed and addressed.

### Security reports

The reports are available in Jenkins build artifacts and local project files:

- Dependency-Check: `dependency-check-report.xml`
- Trivy: `trivy-report-2.0.json`
- ZAP: `zap-reports/zap-report.html`
- ZAP: `zap-reports/zap-report.json`

## 10. Testing

The project includes unit tests and application context tests.

The latest recorded Maven verification result:

- 5 tests executed.
- 0 failures.
- 0 errors.
- 0 skipped.

Command:

```bash
./mvnw clean verify
```

## 11. GitHub Repository

Source code and project configuration:

https://github.com/yassinensir0-web/task-management-devsecops

## 12. Conclusion

This project demonstrates how DevSecOps practices can be integrated into a Spring Boot application through automated testing, code quality analysis, dependency vulnerability detection, container security scanning, Docker image publication, Kubernetes deployment, and dynamic application security testing.

The pipeline helps identify potential problems earlier in the development process and provides security reports that support continuous improvement.
