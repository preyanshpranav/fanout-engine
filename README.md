# Java Backend Engineering Assignments

## Assignment 1: Native Durable Execution Engine

**Objective**  
Implement a durable execution engine in Java that allows normal idiomatic code (loops, conditionals, concurrency) to survive process crashes and resume exactly from the point of interruption without re-executing completed side effects.

Inspired by: DBOS, Temporal, Cadence, Azure Durable Functions.

**Key Features Implemented**
- Generic `step` method with type-safe memoization
- SQLite persistence (`durable.db`) with thread-safe writes
- Automatic sequence numbering via `AtomicInteger` (bonus: no manual IDs required)
- Concurrent step execution using `CompletableFuture`
- Idempotent mock side effects + zombie-step mitigation (crash between execution & commit)
- Employee Onboarding example:
  - Step 1: Create Record (sequential)
  - Steps 2 & 3: Provision Laptop & Access Card (parallel)
  - Step 4: Send Welcome Email (sequential)
- CLI (`App.java`) supports crash simulation (Ctrl+C) and automatic resumption

**How to Run**
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.app.App" -Dexec.args="wf-001 Pranav"
Repeat the same command after killing the process → completed steps are skipped.
Core Files

src/main/java/com/durable/ → engine logic
src/main/java/com/onboarding/ → example workflow
src/main/java/com/app/App.java → CLI runner

Evaluation Notes

Correctly skips completed steps on restart
Thread-safe concurrent SQLite writes
Automatic sequence generation (bonus)
Idempotent steps handle zombie problem