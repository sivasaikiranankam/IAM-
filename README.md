# IAM Automation Framework (Practice Project)

A beginner-friendly, self-contained Identity and Access Management (IAM) testing project.
It starts a small **local demo IAM application** from Java, then tests its UI with Selenium
and its REST endpoints with REST Assured.

> This is a learning simulator, not a production identity provider. It uses in-memory demo
> users and simplified sessions. Do not use real university accounts, passwords, or data.

## Technology stack

- Java 21
- Selenium WebDriver 4
- Cucumber + Gherkin (BDD)
- TestNG (Cucumber test runner)
- Page Object Model (POM)
- REST Assured (API testing)
- Maven (build and dependency management)
- Git / GitHub (source control, optional)
- Jenkinsfile (optional CI example)

## Demo accounts

| Role | Username | Password |
|---|---|---|
| Employee | `employee1` | `Employee123!` |
| Administrator | `admin1` | `Admin123!` |

These are fake credentials used only by the local simulator.

## Requirements

1. JDK 21 installed.
2. Maven installed and available in PATH.
3. Google Chrome installed.
4. Internet access on the first run so Maven can download dependencies and Selenium Manager
   can obtain a compatible ChromeDriver if needed.
5. VS Code with the Java Extension Pack is recommended.

Check your setup in the VS Code terminal:

```bash
java -version
mvn -version
```

Both commands should report Java 21 (or a newer JDK capable of compiling with release 21).

## Run the project

1. Extract the ZIP file.
2. In VS Code, select **File > Open Folder** and open `IAM_Automation_Framework`.
3. Open **Terminal > New Terminal**.
4. Run:

```bash
mvn clean test
```

The project runs in headless Chrome by default. To see the Chrome browser:

```bash
mvn clean test -Dheadless=false
```

To explicitly run headless:

```bash
mvn clean test -Dheadless=true
```

The local demo application starts automatically during the test run. You do not need to start
a separate server or install a database.

## What is tested?

### UI tests (Selenium + Cucumber)

- Employee can sign in and reach the employee dashboard.
- Administrator can sign in and reach the admin dashboard.
- Employee cannot open the admin page directly (authorization check).
- Invalid credentials are rejected.

### API tests (REST Assured + Cucumber)

- Employee is authenticated through the API, but receives HTTP 403 from the admin endpoint.
- Administrator receives HTTP 200 from the admin endpoint.

## Reports and screenshots

After execution, check:

- `target/cucumber-reports/cucumber.html`
- `target/cucumber-reports/cucumber.json`
- `target/screenshots/` (screenshots are saved when a UI scenario fails)

## Project structure

```text
IAM_Automation_Framework
├── pom.xml
├── Jenkinsfile
├── README.md
└── src
    └── test
        ├── java/com/vt/iam
        │   ├── app/DemoIamServer.java
        │   ├── hooks/Hooks.java
        │   ├── pages/LoginPage.java
        │   ├── runner/TestRunner.java
        │   ├── steps/IamSteps.java
        │   └── utils/DriverFactory.java
        └── resources/features/Iam.feature
```

## How to understand the execution flow

1. Cucumber reads `Iam.feature`.
2. `IamSteps.java` connects each Given/When/Then step to Java code.
3. UI steps use `LoginPage.java` (POM), which uses Selenium WebDriver.
4. API steps use REST Assured to call the local IAM REST endpoints.
5. `DemoIamServer.java` supplies predictable demo login, role, and access-control behavior.
6. `Hooks.java` starts/stops the local server, starts/closes Chrome, and captures failure screenshots.
7. TestNG runs the Cucumber scenarios through `TestRunner.java`.
8. Maven downloads dependencies and runs the test suite.

## Common problems

### `mvn is not recognized`
Install Maven and add Maven's `bin` directory to your Windows PATH, then reopen VS Code.

### Java release version error
Run `java -version` and `mvn -version`. Make sure Maven is using JDK 21 or newer.
If `java -version` and `mvn -version` show different Java versions, correct `JAVA_HOME` and PATH.

### ChromeDriver / Selenium Manager error
Make sure Chrome is installed and internet access is available on the first run. A corporate
proxy or firewall may block Selenium Manager from downloading the driver.

### Port 8087 is already in use
Close the other process using port 8087, then run `mvn clean test` again.

## Optional Jenkins setup

The included Jenkinsfile expects a Windows Jenkins agent with tools configured under the exact
names `JDK21` and `Maven`. Update those names in the Jenkinsfile if your Jenkins tool names differ.
The agent needs Chrome installed.

This project is for practice. Before connecting it to a real IAM platform, learn the platform's
approved test environment, test accounts, security rules, and API documentation.
