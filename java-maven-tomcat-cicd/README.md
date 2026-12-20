# Java Maven Tomcat CI/CD Demo

A small **Java 17, Jakarta Servlet 6, Maven WAR** application ready for a Jenkins-to-Tomcat learning project. It includes a greeting API, health endpoint, browser UI, unit tests and Jenkinsfile.

## Requirements

- JDK 17, Maven 3.6.3+, Apache Tomcat **10.1** (not Tomcat 9)
- Jenkins agent with `java`, `mvn`, `curl` available (for the pipeline)
- Tomcat Manager **text API** app available and a dedicated user with **manager-script** role
- Credential stored securely in Jenkins (ID `tomcat-manager`, username/password)

Tomcat 10.1 uses `jakarta.servlet.*`; Tomcat 9's old `javax.servlet.*` API cannot run this app unchanged.

## Build locally

```sh
mvn clean verify
```

Creates `target/devops-demo.war` and runs 3 unit tests. If already installed, copy this WAR to the Tomcat `webapps` directory (in a local lab), then navigate to:

- `http://localhost:8080/devops-demo/`
- `http://localhost:8080/devops-demo/health`
- `http://localhost:8080/devops-demo/api/hello?name=Buddy`

If your server uses a different host or port, adjust those URLs.

## Git + Jenkins workflow

1. Create your own GitHub repository and push this project; do not commit passwords.
2. In Tomcat's `conf/tomcat-users.xml` add a *dedicated* manager user with the `manager-script` role and a strong password, following your Tomcat docs. Limit Tomcat Manager access to the Jenkins host and use TLS for network connections.
3. In Jenkins > Credentials, create Username with password with ID `tomcat-manager` for the Tomcat deployment account.
4. Install/configure Jenkins with Pipeline and Git support. Ensure its agent has JDK 17, Maven and curl.
5. Update `TOMCAT_URL` in `Jenkinsfile`: default `http://127.0.0.1:8080` only works if Jenkins agent can reach Tomcat on its own loopback (for example they run on the same machine). Use `https://tomcat.example.internal` and appropriate network access for remote Tomcat.
6. Create a Jenkins 'Pipeline' job using **Pipeline script from SCM** and point it at the GitHub repository; script path `Jenkinsfile`.
7. Run the job. Stages: Checkout -> Maven test/build -> archive WAR -> Tomcat Manager deployment -> health/API smoke tests.

> **Important:** Manager's `/manager/text/deploy` can respond HTTP 200 even if the text starts with `FAIL`. The Jenkinsfile explicitly checks for `OK - ` and runs smoke tests.

## Example commands

```sh
git init
git add .
git commit -m "Initial Java Maven Tomcat CI/CD demo"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/java-maven-tomcat-cicd.git
git push -u origin main
```

Replace `YOUR_USERNAME` with your own account and create the empty repository first. If Git is not configured, set your local author identity before committing.

## Interview explanation

"My project uses GitHub as source control. Jenkins checks out code and runs Maven's validate/compile/test/package lifecycle. Unit tests must pass. Maven packages a WAR. Jenkins archives the artifact, deploys it using a restricted Tomcat Manager account, then checks `/health` and `/api/hello` to confirm the running application. Secrets are in Jenkins Credentials rather than Git."

## Troubleshooting

- HTTP 404 on `/devops-demo/`: check WAR name, Tomcat deployment logs and correct context path.
- Deployment 401/403: check Jenkins credentials, `manager-script`, and Manager app network restrictions.
- 500/Servlet error: check Tomcat 10.1 / Jakarta compatibility and `catalina` logs.
- Jenkins unable to reach `127.0.0.1`: the agent may run on a different host or container; set a reachable Tomcat address.
- WAR is missing: inspect `mvn clean verify` errors, `target/`, and unit test reports.

## References

- https://tomcat.apache.org/migration-10.1.html
- https://tomcat.apache.org/tomcat-10.1-doc/manager-howto.html
- https://maven.apache.org/plugins/maven-war-plugin/
- https://www.jenkins.io/doc/book/pipeline/
