# GitHub Actions Workflow: Java CI with Maven

This document provides a detailed explanation of the `Java CI with Maven` GitHub Actions workflow. This workflow automates the process of building, testing, analyzing, and packaging a Java project using Maven whenever changes are pushed or pull requests are made to specific branches, or on a defined schedule.

## Workflow Overview

*   **Name:** `Java CI with Maven` - The display name of the workflow in the GitHub Actions UI.
*   **Purpose:** To ensure code quality, stability, and correctness by automatically running builds, tests, static analysis checks, and generating code coverage reports for a Java Maven project. It also helps maintain security by updating the project's dependency graph.

## Triggers

This workflow is configured to run automatically on the following events:

1.  **`push`**:
    *   Triggered when commits are pushed to the `main` or `development` branches.
    *   Ensures the main development lines always have their latest code validated.
2.  **`pull_request`**:
    *   Triggered when a pull request is opened or updated that targets the `main` or `development` branches.
    *   Validates changes proposed in feature branches *before* they are merged.
3.  **`schedule`**:
    *   Triggered on a fixed schedule using a cron expression.
    *   `cron: '15 3 * * *'`: Runs every day at 3:15 AM UTC.
    *   Useful for catching issues that might arise over time (e.g., dependency changes, subtle integration problems) even without active code changes.

## Jobs

The workflow consists of a single job named `build`.

### Job: `build`

This job performs the core CI tasks.

*   **`runs-on: ubuntu-latest`**:
    *   Specifies that the job will execute on a virtual machine running the latest available version of Ubuntu Linux provided by GitHub Actions.

*   **`strategy:` / `matrix:`**:
    *   Defines a build matrix to run the job with different configurations.
    *   **`java-version: [17]`**: Configures the matrix to run the job steps using Java Development Kit (JDK) version 17. 

### Steps

The `build` job executes the following steps sequentially:

1.  **Checkout repository code**
    *   **`name: Checkout repository code`**: A descriptive name for the step shown in the Actions UI.
    *   **`uses: actions/checkout@v4`**: Utilizes the official `actions/checkout` action (version 4).
    *   **Purpose**: This action checks out the repository's source code onto the runner machine, making it available for subsequent steps. It checks out the specific commit that triggered the workflow (e.g., the pushed commit or the head of the pull request).

2.  **Set up JDK**
    *   **`name: Set up JDK ${{ matrix.java-version }}`**: A dynamic name that includes the Java version being used from the matrix.
    *   **`uses: actions/setup-java@v4`**: Utilizes the official `actions/setup-java` action (version 4).
    *   **`with:`**: Provides parameters to the `setup-java` action:
        *   **`java-version: ${{ matrix.java-version }}`**: Specifies the JDK version to install, taking the value from the build matrix (currently '17').
        *   **`distribution: 'temurin'`**: Specifies the JDK distribution to use (Eclipse Temurin, a popular open-source build of OpenJDK).
        *   **`cache: maven`**: Enables caching for Maven dependencies (`~/.m2/repository`). This significantly speeds up subsequent builds by reusing downloaded dependencies instead of fetching them every time.

3.  **Install Graphviz**
    *   **`name: Install Graphviz`**: A descriptive name for the step.
    *   **`run: sudo apt-get install -y graphviz`**: Executes a shell command on the Ubuntu runner using `sudo` (superuser privileges) to install the `graphviz` package via the `apt-get` package manager. The `-y` flag automatically confirms the installation.
    *   **Purpose**: Graphviz is a graph visualization software. While not directly used by the standard Maven build steps shown later, it's often required by tools or plugins that generate diagrams, such as UML diagrams within Javadoc documentation (e.g., using `umlgraph`). This step ensures the tool is available if needed by any part of the build process.

4.  **Make mvnw executable**
    *   **`name: Make mvnw executable`**: A descriptive name for the step.
    *   **`run: chmod +x mvnw`**: Executes the `chmod +x` command on the `mvnw` file (Maven Wrapper script).
    *   **Purpose**: Git does not always preserve execute permissions, especially across different operating systems. This step ensures that the Maven Wrapper script has the necessary execute permissions to be run in the following steps. Using the wrapper (`mvnw`) is recommended as it ensures the build uses the specific Maven version defined in the project, rather than relying on potentially different versions installed globally on the runner.

5.  **Build with Maven**
    *   **`name: Build with Maven`**: A descriptive name for the step.
    *   **`run: ./mvnw -B package --file pom.xml`**: Executes the Maven build using the wrapper.
        *   **`./mvnw`**: Runs the Maven Wrapper script located in the project root.
        *   **`-B`**: Enables Maven's "batch mode". This prevents Maven from using interactive prompts and ensures log output is clean and suitable for CI environments.
        *   **`package`**: Executes the Maven lifecycle up to the `package` phase. This typically involves compiling source code, running unit tests (via Surefire plugin), and packaging the compiled code into its distributable format (e.g., a JAR or WAR file).
        *   **`--file pom.xml`**: Explicitly specifies the Project Object Model (POM) file to use. While often redundant if `pom.xml` is in the root directory, it makes the command explicit.

6.  **Run SpotBugs analysis**
    *   **`name: Run SpotBugs analysis`**: A descriptive name for the step.
    *   **`run: mvn spotbugs:check`**: Executes the `check` goal of the SpotBugs Maven plugin.
    *   **Purpose**: SpotBugs is a static analysis tool that scans Java bytecode for potential bugs and bad practices. This step runs the analysis and fails the build if any issues are found.

7.  **Run Checkstyle analysis**
    *   **`name: Run Checkstyle analysis`**: A descriptive name for the step.
    *   **`run: mvn checkstyle:check --file pom.xml`**: Executes the `check` goal of the Checkstyle Maven plugin.
    *   **Purpose**: Checkstyle is a static analysis tool that verifies code adheres to specified coding standards and conventions (e.g., formatting rules, naming conventions). This step runs the analysis and fails the build if any violations are found. 

8.  **Build, Test, Coverage & Package**
    *   **`name: Build, Test, Coverage & Package`**: A descriptive name for the step.
    *   **`run: mvn -B clean verify jacoco:report`**: Executes several Maven goals.
        *   **`clean`**: Deletes the `target` directory, ensuring a fresh build environment and removing any artifacts from previous steps (like step 5).
        *   **`verify`**: Executes the Maven lifecycle up to the `verify` phase. This includes all phases up to `package` (compile, test, package) *plus* the `integration-test` and `verify` phases. This step effectively re-runs compilation and unit tests, runs integration tests (if configured), and performs any checks configured in the `verify` phase.
        *   **`jacoco:report`**: Executes the `report` goal of the JaCoCo Maven plugin.
    *   **Purpose**: This step performs a clean build, runs all tests (unit and integration), packages the application, and most importantly, generates a code coverage report using JaCoCo (Java Code Coverage library). The `verify` phase ensures that quality checks and integration tests pass before the coverage report is generated. *Requires the `jacoco-maven-plugin` to be configured in the project's `pom.xml`.*

9.  **Upload JaCoCo Code Coverage Report**
    *   **`name: Upload JaCoCo coverage report`**: A descriptive name for the step.
    *   **`uses: actions/upload-artifact@v4`**: Utilizes the official `actions/upload-artifact` action (version 4).
    *   **`with:`**: Provides parameters to the `upload-artifact` action:
        *   **`name: jacoco-report-${{ matrix.java-version }}`**: Sets the name of the artifact to be uploaded. It includes the Java version from the matrix (e.g., `jacoco-report-17`).
        *   **`path: target/site/jacoco`**: Specifies the directory containing the generated JaCoCo report files (typically HTML, XML, CSV) that should be uploaded.
    *   **Purpose**: This step uploads the JaCoCo code coverage report generated in the previous step as a build artifact. This allows developers to download and view the report from the GitHub Actions run summary page to analyze test coverage.

10. **Update Dependency Graph**
    *   **`name: Update dependency graph`**: A descriptive name for the step.
    *   **`uses: advanced-security/maven-dependency-submission-action@v4`**: Utilizes the official `maven-dependency-submission-action` from GitHub Advanced Security (version 4).
    *   **Purpose**: This action analyzes the project's `pom.xml` and submits its dependency information to GitHub. This populates the repository's "Dependency Graph" feature and enables security features like Dependabot alerts, which automatically notify maintainers about known vulnerabilities in the project's dependencies.

---

