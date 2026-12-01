# Coding Task Factory – Innodata AI Hackathon 2026 (Track 01)

An automated Java & Maven-based benchmark synthesis engine that converts repository specifications into deterministic **AI Coding Evaluation Task Packages** complete with unified Git diff patches (`.patch`), structured JSON metadata, and isolated JUnit 5 **Feature & Regression Test Suites**.

## Key Capabilities
- **Multi-Difficulty Task Synthesis:** Generates `MEDIUM` and `HARD` real-world software engineering tasks (e.g., *Thread-Safe Token-Bucket Rate Limiter*, *E-Commerce Pricing*, *Input Sanitization*).
- **Automated Patch & JSON Export:** Exports standardized task schemas (`task_001.json` to `task_003.json`) alongside unified diff patches (`task_001.patch` to `task_003.patch`).
- **Dual-Layer JUnit 5 Verification:** Separates new feature edge-case assertions (`Feature Tests`) from legacy stability checks (`Regression Tests`) to guarantee zero unintended side effects.

## Project Structure
```text
codding-task-factory/
├── pom.xml                                        # Maven + JUnit 5 (5.10.2) Configuration
├── generated_tasks/                               # Exported JSON Task Packages & .patch diffs
└── src/
    ├── main/java/com/innodata/factory/Main.java   # Core Task Factory & Reference Implementations
    └── test/java/com/innodata/factory/AppTest.java # JUnit 5 Feature & Regression Test Suite
```

## How to Run
1. Open the project in **VS Code** with the Java Extension Pack.
2. Run `Main.java` to export all JSON task packages and `.patch` files into `generated_tasks/`.
3. Execute all 6 automated JUnit 5 tests via the **VS Code Testing Panel** (`6/6 Passed`).

## Team Details
- **Track:** Track 01 – Coding Task Factory
- **Team Leader:** Neeraj Kushwaha