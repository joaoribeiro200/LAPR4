# US 103

## 1. Context

This is the first implementation of the project structure. It is intended to provide a standardized and organized foundation for the codebase to support the development of all upcoming user stories. The goal is to ensure that the structure aligns with the envisioned system architecture and integrates necessary tools (e.g., ANTLR).

### 1.1 List of issues

Analysis:
- Assess architectural diagram and identify required modules/components.

Design:
- Design directory structure.
- Define responsibilities for each package/module.

Implement:
- Create folder and module structure.
- Integrate third-party tools (e.g., ANTLR grammar setup).

Test:
- Validate ANTLR integration.
- Ensure project builds successfully.

---

## 2. Requirements

The team needs to establish a clear and modular project structure that reflects the planned architecture and supports the technologies and tools the project will rely on.

**US 103** As a Project Manager, I want the team to configure the project structure to facilitate/accelerate the development of upcoming user stories.

**Acceptance Criteria:**

- US103.1 The folder/module structure aligns with the system’s architectural layers.
- US103.2 Tool integrations (e.g., ANTLR) are correctly set up and usable.
- US103.3 The structure supports scalability and ease of navigation for the development team.
- US103.4 A `README.md` or setup documentation describes the structure and usage.

**Dependencies/References:**

- Figure 4: Envisioned system architecture.
- ANTLR documentation and grammar files.
- This requirement is foundational and affects all future development efforts.

---

## 3. Analysis

A review of the system architecture (Figure 4) was conducted to identify the major components: domain logic, parser, services, and UI (if applicable). The team also reviewed examples of best practices for Java project structures (or relevant language). ANTLR integration was explored to determine required grammar folder, build integration, and output directory.

Decisions:
- Adopt a modular folder structure aligned with clean architecture.
- Use Maven for dependency and build management with ANTLR plugin.
- Separate generated code and handwritten code.

![Qualquer Coisa](us_103/img.png)


---

## 4. Design

### 4.1. Realization

The following folder structure was defined:


Build tool configuration:
- ANTLR plugin configured in pom.xml.
- Output directory for generated parser code set to `resources/ANTLR`.


### 4.2. Applied Patterns

- **Modularization**: Clear separation of concerns between layers.
- **Code Generation**: ANTLR integration for grammar-based code generation.

### 4.3. Acceptance Tests

**Test 1:** Project compiles successfully with ANTLR-generated code.

**Refers to Acceptance Criteria:** US103.2

**Test 2:** Developers can add new modules or grammar rules easily.

**Refers to Acceptance Criteria:** US103.1, US103.3

---

## 5. Implementation


The project structure was implemented based on the agreed-upon architectural design. All core folders and modules were created, including placeholders to ensure smooth onboarding and navigation for team members.

- The `/src/main/resources/ANTLR` directory was created for grammar files used by ANTLR.
- The ANTLR plugin was configured within the build tool (`pom.xml`), allowing grammar files to be compiled into Java classes.
- The structure ensures a clear separation between generated code (e.g., parsers) and manually written business logic or services.
- A `README.md` file was added to explain the purpose of each directory and how to work with the ANTLR grammar.


---

## 6. Integration/Demonstration

The project structure was tested by performing the following steps:

1. **Clone the repository**.
2. **Build the project** using the configured build tool (`mvn compile`).
3. **Verify ANTLR integration** by checking the generated parser classes in the `resources/ANTLR` folder.
4. **Add a sample grammar rule**, regenerate the parser, and validate that the project compiles successfully.

A short walkthrough/demo was conducted during a team meeting to ensure all members understand how to work within the structure.

---

## 7. Observations

The structured layout has provided a clear framework for development, making it easier for the team to organize code and locate functionality. The ANTLR integration was smooth and offers flexibility for extending the grammar in future user stories.

The modular design reflects the architecture in Figure 4 and supports scalability as the system grows. All developers now have a consistent base to work from, which should reduce onboarding time and improve overall productivity.

Future considerations:
- Enforce structure via CI checks or code linters.
- Monitor ANTLR grammar changes through versioning or change tracking.
- Periodically review and adjust folder structure as the project evolves.

