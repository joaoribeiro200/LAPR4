# US 102

## 1. Context

This is the initial implementation of the project repository and project management tooling. It is required to set up the development environment and workflow for the entire team.

### 1.1 List of issues

Implement:
- Create and configure GitHub repository
- Set up GitHub Projects board
- Define team roles and permissions

---

## 2. Requirements

The team must use a centralized GitHub repository to store and manage the codebase. Additionally, a GitHub-integrated project management tool (e.g., GitHub Projects or Trello) must be configured to handle user stories, tasks, and sprints.

**US 102** As a Project Manager, I want the team to use the defined project repository in GitHub and set up a GitHub tool for project management.

**Acceptance Criteria:**

- US102.1 The GitHub repository is created and accessible to the entire team.
- US102.2 Repository access permissions are appropriately configured.
- US102.3 A project board is available and configured with relevant columns (e.g., Daily Meeetings, Sprint Planning, Backlog, Todo , In Progress, Review/Testing, Done.).
- US102.4 Team members can create, assign, and move issues/cards.
- US102.5 The team uses the board actively for planning and tracking.

**Dependencies/References:**

This user story lays the groundwork for all subsequent development work. It is related to infrastructure setup and impacts all other requirements that depend on a functioning repository and workflow.

---

## 3. Analysis

A comparison was made between GitHub Projects  and third-party tools like Trello. GitHub Projects was selected due to its tight integration with issues, pull requests, and GitHub Actions, offering a seamless developer experience.

Relevant findings:
- GitHub Projects offers customizable fields and views.
- No external setup required for native GitHub tools.


Decision: Proceed with GitHub Projects for its native integration and reduced onboarding time.

---

## 4. Design

### 4.1. Realization

The project setup includes:
- A new GitHub repository created under the organization.
- A GitHub Projects board with the following columns: Daily Meeetings, Sprint Planning, Backlog, Todo , In Progress, Review/Testing, Done.

### 4.2. Applied Patterns

- Repository Pattern: Centralized GitHub repository acts as the single source of truth.

### 4.3. Acceptance Tests

**Test 1:** Verify team members can clone the repository and commit code.

**Refers to Acceptance Criteria:** US102.1, US102.2

**Test 2:** Verify users can create and move issues/cards through the board.

**Refers to Acceptance Criteria:** US102.3, US102.4

---

## 5. Implementation

![img.png](img.png)

---

## 6. Integration/Demonstration

**The project repository and project board have been integrated with the team's GitHub organization.**

**Steps to demonstrate:**

- Clone the repository.

- Create a sample issue.

- Move it through the columns in the project board.

- Assign it to a team member.

- Link the issue to a pull request.

---

## 7. Observations

The GitHub repository and project board were successfully set up and are now being used by the team. GitHub Projects was selected for its native integration, offering a lightweight and efficient workflow. A branching strategy has already been established, ensuring consistency in development practices.