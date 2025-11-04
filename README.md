# DevOps Jenkins Demo (Maven + Docker + Jenkins)

This is a minimal end-to-end demo project to teach Jenkins pipeline concepts. It contains:

- A simple Java HTTP app using the JDK HttpServer (stays running so containers don't instantly exit)
- Unit tests (JUnit 5)
- A `Dockerfile` to containerize the app
- A `Jenkinsfile` (Declarative Pipeline) with Windows-friendly `bat` steps

Folder: `devops-jenkins-demo/`

## Quick local run (Windows / PowerShell)

1. Build the project and run unit tests:

```powershell
cd devops-jenkins-demo
mvn -DskipTests=false clean package
```

After success you'll have `target/app.jar`.

2. Build the Docker image and run it:

```powershell
docker build -t devops-demo-app:local .
docker run -d --name devops-demo-app -p 8080:8080 devops-demo-app:local
# open http://localhost:8080 in your browser
```

Stop and remove container:

```powershell
docker rm -f devops-demo-app
```

## Jenkins pipeline (what it does)

The `Jenkinsfile` contains these stages:

- Checkout: pulls code from SCM
- Build: `mvn -DskipTests=true clean package` (compile)
- Unit Test: `mvn test`
- Package: `mvn package` (creates `target/app.jar` via shade)
- SonarQube (optional): runs if `SONAR_HOST_URL` is configured in Jenkins and you have Sonar plugin
- Docker Build: `docker build -t devops-demo-app:${BUILD_NUMBER} .`
- Deploy: stops any previous container and runs the new one on port 8080

Important: the pipeline uses `bat` steps so it works on Windows Jenkins agents.

## Jenkins setup (Windows agent)

1. Ensure Jenkins agent/node has these installed and available on PATH:
   - Java 17 (or the version you set in `pom.xml`)
   - Maven
   - Docker (Docker Desktop or Docker Engine configured for Windows)

2. Create a new Pipeline job in Jenkins and either:
   - Point it to this repository (Pipeline script from SCM) and set `Jenkinsfile` path, or
   - Create a pipeline job and paste the `Jenkinsfile` content in the job's Pipeline section.

3. (Optional) Configure SonarQube in Jenkins Global Tools and give it the name `SonarQube` if you plan to enable Sonar scanning.

4. Run the job. The `Deploy` stage will run the Docker container on the Jenkins agent host (make sure port 8080 is allowed and not blocked by firewall).

## Notes and tips

- The application uses the built-in JDK HttpServer so no additional runtime dependencies are required.
- If you want to target Java 21 instead of 17: install JDK 21 on the Jenkins agent, update `<maven.compiler.release>` to `21` in `pom.xml`, and (optionally) use `jakarta.servlet` APIs if you migrate to a servlet container.
- The `Jenkinsfile` checks for `SONAR_HOST_URL` before running the Sonar stage; configure SonarQube only if available.

## Files

- `pom.xml` - Maven configuration
- `src/main/java/com/example/app/App.java` - app entry + HTTP handler
- `src/test/java/com/example/app/AppTest.java` - unit tests
- `Dockerfile` - container image
- `Jenkinsfile` - pipeline (declarative)
- `.gitignore` - ignores `target/` and IDE files

---
Happy learning! If you want I can also:

- Generate a GitHub Actions workflow that mirrors the Jenkins pipeline
- Add an automated cleanup step in the Jenkinsfile to remove old images
- Change the pipeline to use a specific Windows agent label
