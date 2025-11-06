## JUnit Generator — quick AI instructions

This repo is a Maven plugin (packaging: `maven-plugin`) that generates JUnit 5 tests for Java classes. Keep guidance short and actionable: read these files first and follow the patterns below.

Key files to inspect (entry points):
- `src/main/java/com/junit/generator/core/ClassAnalyzer.java` — reflection + JavaParser AST-based class/method extraction and control flow analysis.
- `src/main/java/com/junit/generator/core/TestGenerator.java` — main orchestration for test content, includes enhanced test generation with edge cases.
- `src/main/java/com/junit/generator/core/EdgeCaseDetector.java` — pattern-based heuristics for detecting common edge cases (null, empty, boundaries).
- `src/main/java/com/junit/generator/core/MethodAnalysisResult.java` — data model holding edge cases, business rules, and control flow info.
- `src/main/java/com/junit/generator/core/CodeTemplate.java` — template variables and helper utilities.
- `src/main/java/com/junit/generator/plugin/MavenPlugin.java` — plugin Mojo (`@Mojo(name = "generate-tests")`) and lifecycle wiring.
- `src/main/resources/templates/junit-template.ftl` — FreeMarker template used to render generated tests with @Nested and edge cases.

Big picture dataflow (enhanced):
Source file → ClassAnalyzer (reflect/parse AST) → EdgeCaseDetector (pattern heuristics) → TestGenerator (merge analysis) → FreeMarker template → generated test with @Nested edge cases

Project-specific conventions and examples
- Tests are structured with descriptive `@DisplayName` and `@Nested` classes (see tests under `test/java/...`). Mirror this in generated output.
- Template variables used in `junit-template.ftl`: `${packageName}`, `${className}`, `${methods}`, `${method.edgeCases}` — edge cases are now part of the model.
- Edge case detection patterns: `EdgeCaseDetector` checks for String (null/empty/whitespace), Collection (empty/single/multiple), numeric (zero/negative/max), Optional (empty/present), boolean (true/false), arrays, and exceptions.
- AST analysis: `ClassAnalyzer.analyzeMethodLogic()` parses source with JavaParser to extract if/else branches, null checks, loops, and Javadoc `@implNote`/`@apiNote` tags.
- File-watching uses Java NIO `WatchService` and an `AtomicBoolean isWatching` flag — always check `isWatching.get()` before performing stateful operations.
- Reflection helpers throw a custom `ReflectionException`; wrap reflective calls accordingly (see `ReflectionUtils`).

Build, test and debug workflows (concrete)
- Full build + tests (requires Java 21 as used in CI):
    mvn clean compile test
- Install plugin locally to test integration in other projects:
    mvn clean install
- Run a single test class (fast debug):
    mvn -Dtest=ClassAnalyzerTest test

Plugin-specific notes
- Mojo name: `generate-tests` and it binds to `GENERATE_SOURCES` phase — changing the phase requires updating `MavenPlugin.java`.
- Plugin configuration uses `@Parameter`; default source dir is `src/main/java` (see field `sourceDirectory`).

Templates & generation
- FreeMarker templates live in `src/main/resources/templates/`. When changing templates, run `mvn process-resources` or a full build to see compiled templates under `target/templates/`.
- Keep templates idempotent: generated classes follow `[ClassName]Test` naming.

Testing conventions
- Unit tests under `test/java/com/junit/generator/...` use JUnit 5 (Jupiter 5.10.x). Generated tests should follow the same imports and structure.

Integration & dependencies
- Notable libs: JavaParser (3.25.7) for optional AST work, FreeMarker (2.3.32), JUnit 5 (5.10.x).
- Cross-component calls: `JUnitGeneratorPlugin` orchestrates `ClassAnalyzer → TestGenerator → FileWatcher` and uses callbacks like `onFileChange(String)`.

When editing code
- Preserve thread-safety in `FileWatcher` and maintain public API compatibility of `TestGenerator` (it’s used by the plugin and possibly external callers).
- Prefer try-with-resources for file IO and rethrow/wrap reflection errors in `ReflectionException`.

If anything is unclear or you need more details (example inputs/outputs, expected template variables, or a failing test to reproduce locally), ask and I will expand this file with small code examples or run the build/tests locally.

Files that exemplify important patterns: `ClassAnalyzer.java` (AST + reflection), `EdgeCaseDetector.java` (pattern matching), `TestGenerator.java` (orchestration), `MethodAnalysisResult.java` (data model), `TestCase.java` (edge case representation), `CodeTemplate.java`, `MavenPlugin.java`, `ReflectionUtils` and `src/main/resources/templates/junit-template.ftl` (enhanced with @Nested edge cases).

— end