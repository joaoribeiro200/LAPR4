# US 341 - Register Figure

## 1. Context

This user story enables the registration of new figures for drone shows using a specialized Domain Specific Language (DSL). The system allows users to create figures by specifying a category, providing a DSL-compliant description that defines the figure's choreography, setting exclusivity parameters, and associating required drone types. The DSL description undergoes rigorous validation to ensure syntactic correctness before the figure is persisted in the system.

### 1.1 List of issues

**Analysis:**
- Determine how to register a new figure with proper DSL validation
- Implement comprehensive DSL syntax validation using ANTLR grammar
- Design the figure creation process with category and drone type selection
- Handle complex multi-line DSL input with proper termination markers
- Ensure proper association between figures and their required drone types

**Design:**
- Define the interaction between UI, controller, and domain layers
- Design the DSL validation process using grammar-based parsing
- Plan the user interface for complex multi-line text input
- Handle the relationship between figures, categories, and drone types

**Implementation:**
- Reutilize the `RegisterFigureUI`, `FigureController`, and domain methods
- Add comprehensive DSL validation functionality using ANTLR
- Implement proper error handling and user feedback for DSL validation failures
- Ensure proper persistence of figures with their associations

---

## 2. Requirements

**US341** - Validate figure description.

**Acceptance Criteria:**
- The system must allow users to register new figures with proper validation
- The system must require selection of an active figure category from available options
- The system must accept multi-line DSL descriptions with proper termination handling
- The system must validate DSL descriptions against the defined grammar before registration
- The system must support DSL syntax including:
  - Version declarations (`DSL version 1.0;`)
  - Variable declarations with types (DroneType, Position, Velocity, etc.)
  - Function calls (lightsOn, lightsOff, move, rotate, pause, movePos)
  - Control structures (group/endgroup, before/endbefore, after/endafter)
  - Mathematical expressions and literals
  - String literals, boolean literals, and numeric literals
- The system must allow setting figure exclusivity (exclusive/non-exclusive)
- The system must require selection of at least one drone type from available options
- The system must support multiple drone type selection via comma-separated input
- The system must create figures in DRAFT status initially
- The system must provide comprehensive error messages for DSL validation failures
- The system must handle invalid input gracefully with appropriate user feedback
- The system must allow operation cancellation at any step
- The system must display success confirmation upon successful registration

**Dependencies/References:**
- **Figure Category Management:** Requires active figure categories in the system
- **Drone Type Management:** Requires drone types available for association
- **DSL Grammar:** Depends on the us251 ANTLR grammar for description validation

---

## 3. Analysis

## 4. Design

### 4.1 Architecture Overview

The implementation follows a layered architecture with specialized DSL validation:

- **Presentation Layer**: `RegisterFigureUI` handles complex user interactions and multi-line input
- **Application Layer**: `FigureController` coordinates business operations and DSL validation
- **Domain Layer**: `Figure`, `FigureCategory`, `DroneType` entities manage business logic
- **DSL Layer**: `DSLPlugin` provides grammar-based validation using ANTLR
- **Infrastructure Layer**: Repository patterns for data persistence

## 5. Implementation

### 5.1 Main Implementation Classes

The implementation consists of:

1. **RegisterFigureUI**: Console interface providing step-by-step figure registration with complex input handling
2. **FigureController**: Application controller managing business operations and DSL validation coordination
3. **DSLPlugin**: Specialized validation service using ANTLR-generated parser for DSL syntax checking
4. **Figure Domain Class**: Entity managing figure data, status, and associations with categories and drone types
5. **Input Handling Methods**: Sophisticated UI methods for category selection, multi-line text input, and drone type selection

### 5.2 Key Implementation Details

#### DSL Validation Implementation
```java
public static boolean isValid(String dslCode) {
    try {
        validateDSL(dslCode);
        return true;
    } catch (RuntimeException e) {
        return false;
    }
}

public static void validateDSL(String dslCode) {
    CharStream charStream = CharStreams.fromString(dslCode);
    us251Lexer lexer = new us251Lexer(charStream);
    CommonTokenStream tokens = new CommonTokenStream(lexer);
    us251Parser parser = new us251Parser(tokens);

    parser.removeErrorListeners();
    parser.addErrorListener(new BaseErrorListener() {
        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                                int line, int charPositionInLine, String msg,
                                RecognitionException e) {
            throw new RuntimeException("Erro de sintaxe na linha " + line + ":" + charPositionInLine + " - " + msg);
        }
    });

    parser.program(); // Parse the complete program
}
```

#### Figure Registration with Validation
```java
public Figure registerFigure(FigureCategory category, String description, boolean isExclusive, Set<DroneType> droneTypes) {
    if (!DSLPlugin.isValid(description)) {
        throw new IllegalArgumentException("Invalid figure DSL description. Please correct the syntax.");
    }

    Figure figure = new Figure(category, description, isExclusive, droneTypes);
    return figureRepository.save(figure);
}
```

#### Multi-line DSL Input Handling
```java
System.out.println("Enter the description (type 'EOF' on a new line to finish):");
Scanner scanner = new Scanner(System.in);
StringBuilder descriptionBuilder = new StringBuilder();
String line;

while (scanner.hasNextLine()) {
    line = scanner.nextLine();
    if (line.equalsIgnoreCase("EOF")) {
        break;
    }
    descriptionBuilder.append(line).append("\n");
}

String description = descriptionBuilder.toString().trim();
```

#### Drone Type Selection with Validation
```java
private Set<DroneType> inputDroneTypes() {
    // Display available drone types
    for (int i = 0; i < types.size(); i++) {
        System.out.printf("%d. %s%n", i + 1, types.get(i).getName());
    }

    String input = Console.readLine("Select drone types (comma separated numbers, 0 to cancel): ");
    if (input.trim().equals("0")) return Collections.emptySet();

    Set<DroneType> selected = new HashSet<>();
    String[] parts = input.split(",");
    for (String part : parts) {
        try {
            int index = Integer.parseInt(part.trim());
            if (index >= 1 && index <= types.size()) {
                selected.add(types.get(index - 1));
            } else {
                System.out.println("⚠️ Ignored invalid index: " + part.trim());
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Ignored invalid input: " + part.trim());
        }
    }

    return selected;
}
```

### 5.3 DSL Validation Detailed Analysis

#### Grammar-Based Validation
The system uses ANTLR-generated lexer and parser for robust DSL validation:

**Lexical Analysis:**
- Tokenizes input according to defined patterns
- Recognizes keywords, literals, operators, and identifiers
- Handles whitespace and comment processing

**Syntax Analysis:**
- Validates program structure against grammar rules
- Ensures proper statement ordering and nesting
- Validates type declarations and function calls
- Checks control structure matching (group/endgroup pairs)

**Error Reporting:**
- Provides precise error location (line and column)
- Generates descriptive error messages
- Supports localized error messages (Portuguese)
- Enables graceful failure handling

#### Example Valid DSL Description
```
DSL version 1.0;

DroneType mainDrone;
Position startPos(0, 0, 0);
Position endPos(10, 5, 3);

group
    mainDrone.lightsOn();
    mainDrone.movePos(startPos);
    mainDrone.pause(2);
    mainDrone.movePos(endPos);
    mainDrone.lightsOff();
endgroup
```

#### Common DSL Validation Errors
- **Missing semicolons**: Statement termination errors
- **Unmatched control structures**: Missing endgroup, endbefore, endafter
- **Invalid function names**: Unsupported function calls
- **Type mismatches**: Invalid type declarations or assignments
- **Syntax errors**: Malformed expressions or statements

---

## 6. Integration/Demonstration

### 6.1 User Interface Flow

The UI provides a comprehensive registration workflow:

1. **Category Selection**: Display and selection of active figure categories
2. **DSL Description Input**: Multi-line text input with EOF termination
3. **Exclusivity Setting**: Boolean selection for figure exclusivity
4. **Drone Type Selection**: Multi-selection with comma-separated input
5. **Validation Processing**: DSL syntax validation with detailed error reporting
6. **Registration Confirmation**: Success message with figure details
7. **Error Handling**: Comprehensive error messages and recovery options

### 6.2 DSL Validation Integration

The validation process is seamlessly integrated:
- **Real-time Validation**: DSL is validated before figure creation
- **Detailed Error Reporting**: Syntax errors include line/column information
- **User-Friendly Messages**: Technical errors translated to actionable feedback
- **Validation Feedback**: Clear indication of validation success or failure

---

## 7. Observations

### 7.1 Technical Sophistication

#### DSL Validation Complexity
The DSL validation represents a sophisticated technical implementation:
- **Grammar-Based Parsing**: Uses formal grammar definition for validation
- **ANTLR Integration**: Leverages industry-standard parser generator
- **Error Recovery**: Graceful handling of syntax errors with detailed reporting
- **Extensibility**: Grammar-based approach allows easy language extension

#### Multi-line Input Handling
The UI handles complex input scenarios:
- **Termination Markers**: Uses 'EOF' for multi-line input completion
- **Input Buffering**: Proper handling of line-by-line input accumulation
- **Whitespace Management**: Proper trimming and formatting of input text

### 7.3 Business Value

This user story provides significant business value:
- **Choreography Definition**: Enables precise definition of drone figure movements
- **Quality Assurance**: DSL validation prevents malformed figure descriptions
- **Reusability**: Figures can be reused across multiple show proposals
- **Categorization**: Organized figure management through categories
- **Flexibility**: Support for different drone types and exclusivity settings

### 7.4 Potential Improvements

- **DSL Editor Integration**: Visual DSL editor with syntax highlighting
- **DSL Templates**: Pre-defined templates for common figure patterns
- **Validation Preview**: Real-time validation feedback during input
- **Import/Export**: DSL file import/export functionality
- **Version Control**: DSL description versioning and change tracking
- **Simulation Integration**: Visual preview of DSL-defined choreography
- **Advanced Error Recovery**: Suggestion-based error correction
- **Performance Optimization**: Caching of parsed DSL for repeated validation