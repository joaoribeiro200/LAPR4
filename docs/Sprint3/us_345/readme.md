# US 345 - Drone Language Analyzer

## 1. Context

This user story addresses the need for a flexible system capable of analyzing and validating programs written in various drone-specific languages. As different drone models may use different programming languages or dialects, dedicated analyzer classes are essential. This allows Drone Technicians to analyze and validate drone programs for different languages as new drone types are integrated into the system. Each analyzer is responsible for the syntactical and semantic validation of code for a specific drone language. This capability is foundational for US346 (Validation of a drone program), which will utilize these analyzers.

### 1.1 List of issues

**Analysis:**
-   Determine standard patterns for drone language validation analyzers.
-   Define how the system will handle different drone languages through dedicated analyzers.
-   Establish how a specific analyzer is selected for a given drone program (e.g., based on drone model, language identifier).
-   Specify the format for validation results, including error reporting.
-   Consider how existing ANTLR grammars (like `DroneOne.g4`, `DroneTwo.g4`) can be leveraged within these analyzers, similar to the approach in US340 for figure DSL validation.

**Design:**
-   Define analyzer classes for each drone language (e.g., `DroneOneAnalyzer`, `DroneTwoAnalyzer`).
-   Design semantic visitors to handle language-specific parsing and validation logic using ANTLR.
-   Structure analyzer implementations to encapsulate language-specific parsing and validation logic.
-   Define how drone language identifiers will be associated with drone models or types to enable correct analyzer selection.

**Implementation:**
-   Implement the `DroneOneAnalyzer` and `DroneTwoAnalyzer` classes.
-   Implement semantic visitors (`DroneOneSemanticVisitor`, `DroneTwoSemanticVisitor`) for language-specific validation rules.
-   Develop concrete analyzers for drone languages based on their respective grammars (`DroneOne.g4`, `DroneTwo.g4`).
-   Generate ANTLR parsers and lexers for each drone language.

**Test:** (Conceptual tests)
-   Test analyzer functionality for each drone language.
-   Test successful validation of correct drone programs for supported languages.
-   Test failed validation of incorrect drone programs, ensuring accurate error messages and line numbers.
-   Test semantic validation rules specific to each drone language.
-   Test the file-based analysis capabilities.

---

## 2. Requirements

**US345** - As a Drone Tech, I want to deploy and configure analyzers to be used by the system to analyse/validate a drone program. There must be an analyzer for each different drone language.

**Acceptance Criteria:**
-   The system must provide well-defined analyzer classes for drone language validation.
-   It must be possible to add new analyzers for different drone languages following the established pattern.
-   The system must allow identification of which analyzer to use based on the drone's language.
-   When requested to validate a drone program, the system must use the appropriate analyzer based on the drone's language.
-   Each analyzer must be able to parse and report syntactical and semantic correctness of the drone program code.
-   In case of syntax or semantic errors, the analyzer should provide meaningful error messages, ideally including context information.
-   The system should support file-based analysis capabilities for processing drone program files.

**Dependencies/References:**
-   **US346 (Validation of a drone program):** This US will consume the analyzers developed under US345.
-   **DroneOne.g4 and DroneTwo.g4:** The grammars for specific drone languages that require analyzers.
-   **US340 (DSL Plugin):** The implementation of the figure DSL validation plugin (`DSLPlugin.java` for `us251` grammar, located at `shodrone/core/src/main/java/com/shodrone/infrastructure/persistence/DSLPlugin/DSLPlugin.java`) provides an architectural pattern for creating ANTLR-based validation.

---

## 3. Analysis

### 3.1. Domain Model (DM)

The primary components for this system include:

-   **`DroneOneAnalyzer` (Analyzer Class):** Analyzes and validates programs written in the DroneOne language. Uses ANTLR-generated parsers and semantic visitors. Resides in `com.shodrone.DroneProgramManagement.DroneOne`.
-   **`DroneTwoAnalyzer` (Analyzer Class):** Analyzes and validates programs written in the DroneTwo language. Uses ANTLR-generated parsers and semantic visitors. Resides in `com.shodrone.DroneProgramManagement.DroneTwo`.
-   **`DroneOneSemanticVisitor` (Visitor Class):** Performs semantic analysis for DroneOne language programs, checking language-specific rules and constraints. Returns error messages as List<String>.
-   **`DroneTwoSemanticVisitor` (Visitor Class):** Performs semantic analysis for DroneTwo language programs, checking language-specific rules and constraints. Returns error messages as List<String>.
-   **ANTLR Generated Classes:** Lexers and parsers generated from `DroneOne.g4` and `DroneTwo.g4` grammars.
-   **`ProgrammingLanguage` (Value Object):** Existing domain entity in `com.shodrone.dronemanagement.domain` that represents programming languages supported by drone models.

The detailed PlantUML code for the domain model can be found in `puml/domain-model/us345-domain-model.puml`.

![Domain model for US345](png/domain-model/us345-domain-model.png)

---

## 4. Design

| Interaction ID | Question: What class is responsible for?                                             | Answer                                                                    |
|----------------|--------------------------------------------------------------------------------------|---------------------------------------------------------------------------|
| Step 1         | ...analyzing and validating DroneOne language programs?                             | `DroneOneAnalyzer`                                                        |
| Step 2         | ...analyzing and validating DroneTwo language programs?                             | `DroneTwoAnalyzer`                                                        |
| Step 3         | ...performing semantic validation for DroneOne programs?                            | `DroneOneSemanticVisitor`                                                 |
| Step 4         | ...performing semantic validation for DroneTwo programs?                            | `DroneTwoSemanticVisitor`                                                 |
| Step 5         | ...parsing DroneOne language syntax?                                                | ANTLR-generated `DroneOneParser` and `DroneOneLexer`                     |
| Step 6         | ...parsing DroneTwo language syntax?                                                | ANTLR-generated `DroneTwoParser` and `DroneTwoLexer`                     |
| Step 7         | ...providing file-based analysis capabilities?                                      | Analyzer classes (`DroneOneAnalyzer`, `DroneTwoAnalyzer`)                |

### 4.1. Realization

#### System Sequence Diagram (SSD)

The sequence diagram shows how a drone program file is analyzed using the appropriate analyzer based on the drone language:

1. An **Actor** (e.g., Drone Tech) initiates a request to analyze a drone program file.
2. The system determines the appropriate analyzer based on the drone language (DroneOne or DroneTwo).
3. The analyzer reads the file and creates ANTLR lexer and parser instances.
4. The parser generates a parse tree from the program code.
5. The semantic visitor traverses the parse tree and performs validation.
6. Error messages are collected and returned to the actor.

![US345 - System Sequence Diagram](png/sequence-diagram/us345-sequence-diagram.png)

#### Class Diagram

The class diagram provides a detailed view of the classes involved in the US345 analyzer mechanism, their attributes, methods, and relationships.

Key components represented:
-   **`DroneOneAnalyzer`** (in `com.shodrone.DroneProgramManagement.DroneOne`): Provides static method `analyzeFile(String filePath)` that returns `List<String>` of error messages.
-   **`DroneTwoAnalyzer`** (in `com.shodrone.DroneProgramManagement.DroneTwo`): Provides static method `analyzeFile(String filePath)` that returns `List<String>` of error messages.
-   **`DroneOneSemanticVisitor`** (in `com.shodrone.DroneProgramManagement.DroneOne`): Extends `DroneOneBaseVisitor<Void>` and provides semantic validation logic.
-   **`DroneTwoSemanticVisitor`** (in `com.shodrone.DroneProgramManagement.DroneTwo`): Extends `DroneTwoBaseVisitor<Void>` and provides semantic validation logic.
-   **ANTLR Generated Classes:** `DroneOneLexer`, `DroneOneParser`, `DroneTwoLexer`, `DroneTwoParser` generated from respective grammar files.
-   **`ProgrammingLanguage`** (in `com.shodrone.dronemanagement.domain`): Existing domain entity providing language identification.

The detailed PlantUML code for the class diagram can be found in `puml/class-diagram/us345-class-diagram.puml`.

![US345 - Class Diagram](png/class-diagram/us345-class-diagram.png)

### 4.2. Acceptance Tests (Conceptual)

-   **Verify DroneOne Analysis:**
    -   Input: A valid DroneOne program file.
    -   Action: Call `DroneOneAnalyzer.analyzeFile(filePath)`.
    -   Expected: Returns empty list (no errors).
-   **Verify DroneOne Error Detection:**
    -   Input: A DroneOne program file with semantic errors.
    -   Action: Call `DroneOneAnalyzer.analyzeFile(filePath)`.
    -   Expected: Returns list with descriptive error messages.
-   **Verify DroneTwo Analysis:**
    -   Input: A valid DroneTwo program file.
    -   Action: Call `DroneTwoAnalyzer.analyzeFile(filePath)`.
    -   Expected: Returns empty list (no errors).
-   **Verify DroneTwo Error Detection:**
    -   Input: A DroneTwo program file with semantic errors.
    -   Action: Call `DroneTwoAnalyzer.analyzeFile(filePath)`.
    -   Expected: Returns list with descriptive error messages.
-   **Verify File Processing:**
    -   Test that analyzers can properly read and process files from the file system.
    -   Test error handling for non-existent or unreadable files.

---

## 5. Implementation

The implementation consists of analyzer classes that use ANTLR-generated parsers and custom semantic visitors for validation.

### 5.1. Analyzer Classes

**DroneOneAnalyzer.java** (in `com.shodrone.DroneProgramManagement.DroneOne`):
```java
package com.shodrone.DroneProgramManagement.DroneOne;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class DroneOneAnalyzer {

    public static List<String> analyzeFile(String filePath) throws IOException {
        DroneOneLexer lexer = new DroneOneLexer(CharStreams.fromPath(Paths.get(filePath)));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        DroneOneParser parser = new DroneOneParser(tokens);
        ParseTree tree = parser.program();
        
        DroneOneSemanticVisitor semanticVisitor = new DroneOneSemanticVisitor();
        semanticVisitor.visit(tree);
        
        return semanticVisitor.getErrorMessages();
    }
    
    // Main method for testing
    public static void main(String[] args) {
        try {
            String filePath = "shodrone/core/src/main/antlr4/sample_us253_1";
            List<String> errors = analyzeFile(filePath);
            
            if (errors.isEmpty()) {
                System.out.println("Análise semântica concluída sem erros.");
            } else {
                System.out.println("Análise semântica encontrou os seguintes erros:");
                for (String error : errors) {
                    System.out.println("- " + error);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }
}
```

**DroneTwoAnalyzer.java** (in `com.shodrone.DroneProgramManagement.DroneTwo`):
```java
package com.shodrone.DroneProgramManagement.DroneTwo;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;

public class DroneTwoAnalyzer {
    
    public static List<String> analyzeFile(String filePath) throws IOException {
        DroneTwoLexer lexer = new DroneTwoLexer(CharStreams.fromPath(Paths.get(filePath)));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        DroneTwoParser parser = new DroneTwoParser(tokens);
        ParseTree tree = parser.program();
        
        DroneTwoSemanticVisitor semanticVisitor = new DroneTwoSemanticVisitor();
        semanticVisitor.visit(tree);
        
        return semanticVisitor.getErrorMessages();
    }
    
    // Main method for testing
    public static void main(String[] args) {
        try {
            String filePath = "shodrone/core/src/main/antlr4/sample_us253_2";
            List<String> errors = analyzeFile(filePath);
            
            if (errors.isEmpty()) {
                System.out.println("Análise semântica concluída sem erros.");
            } else {
                System.out.println("Análise semântica encontrou os seguintes erros:");
                for (String error : errors) {
                    System.out.println("- " + error);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }
}
```

### 5.2. Semantic Visitors

The semantic visitors extend the ANTLR-generated base visitor classes and implement language-specific validation rules. They maintain lists of error messages and implement methods for different language constructs.

**Key features of the semantic visitors:**
- Maintain symbol tables for variable tracking
- Validate language-specific semantic rules
- Check for required language constructs (e.g., takeOff and land in DroneOne)
- Provide detailed error messages with context

### 5.3. ANTLR Integration

The system uses ANTLR 4.13.2 to generate lexers and parsers from the grammar files:
- `DroneOne.g4` → generates `DroneOneLexer.java`, `DroneOneParser.java`, etc.
- `DroneTwo.g4` → generates `DroneTwoLexer.java`, `DroneTwoParser.java`, etc.

The generated classes are located in:
- `com.shodrone.DroneProgramManagement.DroneOne.*`
- `com.shodrone.DroneProgramManagement.DroneTwo.*`

---

## 6. Integration/Demonstration

### 6.1. Usage Pattern

1. **File-based Analysis:**
   ```java
   try {
       List<String> errors = DroneOneAnalyzer.analyzeFile("path/to/drone/program.d1");
       if (errors.isEmpty()) {
           System.out.println("Program is valid");
       } else {
           errors.forEach(System.out::println);
       }
   } catch (IOException e) {
       System.err.println("File error: " + e.getMessage());
   }
   ```

2. **Integration with US346:**
   - US346 (Validation of a drone program) can use these analyzers by:
     - Determining the drone language type
     - Calling the appropriate analyzer method
     - Processing the returned error list

### 6.2. Demonstration Steps

1. **Prepare test files:**
   - Valid DroneOne program file
   - Invalid DroneOne program file (with semantic errors)
   - Valid DroneTwo program file
   - Invalid DroneTwo program file (with semantic errors)

2. **Run analysis:**
   - Execute `DroneOneAnalyzer.main()` with various test files
   - Execute `DroneTwoAnalyzer.main()` with various test files
   - Verify error detection and reporting

3. **Expected outcomes:**
   - Valid programs: "Análise semântica concluída sem erros."
   - Invalid programs: List of specific error messages
   - File errors: IOException handling

---

## 7. Observations

-   **Analyzer-based Architecture:** The implementation uses dedicated analyzer classes rather than a plugin architecture, which provides a simpler and more direct approach for the current requirements.
-   **ANTLR Integration:** Leveraging ANTLR for parsing provides robust grammar-based validation and makes it easy to extend or modify language rules.
-   **Semantic Validation:** The semantic visitors provide language-specific validation beyond syntax checking, ensuring programs follow the intended semantics of each drone language.
-   **File-based Processing:** The analyzers are designed for file-based analysis, which aligns with typical workflow where drone programs are stored as files.
-   **Extensibility:** New drone languages can be added by following the established pattern: create grammar file, generate ANTLR classes, implement analyzer class and semantic visitor.
-   **Error Reporting:** The system provides meaningful error messages that help developers identify and fix issues in their drone programs.
-   **Separation of Concerns:** Each language has its own package and analyzer, providing clear separation and maintainability.
