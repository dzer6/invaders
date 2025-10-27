# Space Invaders Radar Detection System

A functional Clojure application that detects known ASCII invader patterns in radar samples using bit matrix comparison and fuzzy matching with Hamming distance.

## Overview

This project implements a pattern matching system that:
- Parses ASCII art patterns (invaders) and radar samples into binary matrices
- Uses a sliding window algorithm to search for invader patterns in radar data
- Supports fuzzy matching with configurable mismatch tolerance
- Built using pure functional programming principles in Clojure

## Functional Programming Principles

This implementation demonstrates key functional programming concepts:

- **Pure Functions**: All core logic is implemented with pure functions (no side effects)
- **Immutable Data Structures**: Uses Clojure's persistent vectors throughout
- **Higher-Order Functions**: Leverages `map`, `reduce`, `filter`, `for` comprehensions
- **Function Composition**: Small, focused functions that compose cleanly
- **Data-Oriented Design**: Represents all data as immutable structures
- **Clear Separation of Concerns**: Organized into focused namespaces

## Project Structure

```
invaders/
├── deps.edn                    # Project dependencies
├── README.md                   # This file
├── src/radar/
│   ├── core.clj               # Main entry point & CLI
│   ├── parser.clj             # ASCII → bit matrix conversion
│   ├── matcher.clj            # Pattern matching logic
│   └── utils.clj              # Matrix utilities
├── test/radar/
│   ├── core_test.clj          # Core/CLI tests
│   ├── parser_test.clj        # Parser tests
│   ├── matcher_test.clj       # Matcher tests
│   ├── utils_test.clj         # Utils tests
│   └── test_runner.clj        # Test orchestration
└── resources/
    ├── radar.txt              # Radar sample
    ├── invader1.txt           # First invader pattern
    └── invader2.txt           # Second invader pattern
```

## Installation

### Prerequisites

- Java 8 or higher
- Clojure CLI tools (1.11.1 or higher)

### Setup

Clone this repository and navigate to the project directory:

```bash
cd invaders
```

## Usage

### Basic Usage

Detect invaders with default settings (max-mismatches = 5):

```bash
clj -M -m radar.core resources/radar.txt resources/invader1.txt resources/invader2.txt
```

### Custom Mismatch Threshold

Search with stricter matching (fewer allowed mismatches):

```bash
clj -M -m radar.core --max-mismatches 3 resources/radar.txt resources/invader1.txt
```

Search with more permissive matching:

```bash
clj -M -m radar.core --max-mismatches 10 resources/radar.txt resources/invader1.txt resources/invader2.txt
```

### Get Help

```bash
clj -M -m radar.core --help
```

## Input Format

### Radar Sample

A text file containing ASCII art where:
- `o` or `O` represents a radar blip (converted to binary 1)
- `-` or any other character represents empty space (converted to binary 0)

Example:
```
----o--oo----o--ooo--ooo--o------o---oo-o----oo---o--o---------o----o------o-------------o--o--o--o-
--o-o-----oooooooo-oooooo---o---o----o------ooo-o---o--o----o------o--o---ooo-----o--oo-o------o----
```

### Invader Patterns

Text files containing smaller ASCII art patterns representing known invaders:

Example (invader1.txt):
```
--o-----o--
---o---o---
--ooooooo--
-oo-ooo-oo-
ooooooooooo
o-ooooooo-o
o-o-----o-o
---oo-oo---
```

## Output Format

The program outputs detected invader matches to stdout:

```
Scanning radar with max-mismatches=5...

Invader: invader1
  Match at (x=14, y=1) with 3 mismatches
  Match at (x=45, y=12) with 2 mismatches

Invader: invader2
  Match at (x=88, y=32) with 1 mismatch
  Match at (x=23, y=15) with 0 mismatches
```

Where:
- `x` is the column position (0-indexed)
- `y` is the row position (0-indexed)
- Position refers to the top-left corner of the detected invader

## Testing

### Running Tests

Run all unit tests:

```bash
clj -M:test -m radar.test-runner
```

### Test Coverage

Run coverage analysis with cloverage:

```bash
clj -M:coverage
```

### Test Statistics

- **38 test cases** with **200 assertions**
- **MECE Principle**: Tests structured following Mutually Exclusive, Collectively Exhaustive methodology
- **Comprehensive Edge Case Coverage**: All boundary conditions, extreme values, and special cases tested
- **Coverage**: 91.84% line coverage, 77.12% form coverage
  - `radar.parser`: 100% coverage
  - `radar.utils`: 100% coverage
  - `radar.matcher`: 100% coverage
  - `radar.core`: 86.67% coverage (CLI wrapper excluded)

### Code Quality

Run linter checks:

```bash
clj-kondo --lint src test
```

All code passes with **0 errors, 0 warnings**.

### MECE Testing Methodology

Tests are structured using the **MECE (Mutually Exclusive, Collectively Exhaustive)** principle:

- **Mutually Exclusive**: Each test case covers a distinct scenario without overlap
- **Collectively Exhaustive**: Together, tests cover all possible input/output scenarios

Example MECE structure for `validate-args`:
- **Mutually Exclusive Categories**:
  - Help requests (returns help message)
  - Errors (no args, missing files, invalid options)
  - Valid inputs (minimum args, multiple files, custom options)
- **Collectively Exhaustive**: All possible CLI argument scenarios are covered

This approach ensures complete test coverage without redundancy.

## Algorithm

The detection algorithm works as follows:

1. **Parse Input**: Convert ASCII patterns to 2D binary matrices
   - `'o'` and `'O'` → `1`
   - `'-'` → `0`
   - **Time Complexity**: O(m × n) where m = rows, n = columns

2. **Sliding Window**: For each possible position (i, j) in the radar:
   - Extract a window matching the invader dimensions
   - Calculate Hamming distance between window and invader pattern
   - Record as match if distance ≤ max-mismatches threshold
   - **Time Complexity**: O(R × C × I × J) where:
     - R × C = radar dimensions
     - I × J = invader dimensions

3. **Hamming Distance**: Count of bit positions where two matrices differ
   - Allows for fuzzy matching (handles noise/false positives)
   - **Time Complexity**: O(I × J) per comparison

### Overall Complexity

For detecting k invaders in a radar sample:
- **Time**: O(k × R × C × I × J)
- **Space**: O(R × C + k × I × J) for storing matrices

This is an efficient brute-force approach suitable for small-to-medium sized patterns. For very large inputs, optimizations like Boyer-Moore or KMP-style pattern matching could be applied.

## Implementation Details

### Key Functions

**Parser (`radar.parser`)**
- `char->bit`: Converts ASCII characters to binary ('o'/'O' → 1, all others → 0)
  - Time: O(1)
- `line->bits`: Transforms a line into a bit vector
  - Time: O(n) where n = line length
- `lines->matrix`: Creates 2D bit matrix from lines
  - Time: O(m × n), Space: O(m × n)
- `parse-file`: Reads and parses files
  - Time: O(m × n), Space: O(m × n)

**Utils (`radar.utils`)**
- `submatrix`: Extracts a window from a matrix
  - Time: O(h × w), Space: O(h × w) for submatrix
- `hamming-distance`: Calculates bit differences between matrices
  - Time: O(h × w), Space: O(h × w) for temporary flattened sequences

**Matcher (`radar.matcher`)** - Core Algorithm
- `find-matches`: Locates all matches for one invader using sliding window
  - Time: **O(R × C × I × J)** where R×C = radar size, I×J = invader size
  - Space: O(I × J) per iteration
  - This is the computational bottleneck
- `detect-invaders`: Searches for multiple invaders
  - Time: **O(k × R × C × I × J)** where k = number of invaders
  - Space: O(k × m) where m = average matches per invader

**Core (`radar.core`)**
- `-main`: CLI entry point with argument parsing
- `run`: Main application orchestration

## Examples

### Example 1: Exact Match

With `--max-mismatches 0`, only perfect matches are detected:

```bash
clj -M -m radar.core --max-mismatches 0 resources/radar.txt resources/invader1.txt
```

### Example 2: Tolerant Matching

With higher thresholds, detects invaders even with some noise:

```bash
clj -M -m radar.core --max-mismatches 10 resources/radar.txt resources/invader1.txt resources/invader2.txt
```

## Contributing

This project demonstrates functional programming principles. When contributing:

1. **Functional Programming**: Maintain pure functions (no side effects in core logic)
2. **Immutable Data**: Use immutable data structures throughout
3. **Test Coverage**: Write comprehensive unit tests with >90% line coverage
4. **MECE Testing**: Structure tests following the Mutually Exclusive, Collectively Exhaustive principle
5. **Code Quality**: Ensure clj-kondo passes with 0 warnings
6. **Namespace Organization**: Follow the existing clear separation of concerns

## License

MIT License - Feel free to use this code for learning and projects.

## Author

Created as a demonstration of functional programming in Clojure for pattern matching and matrix operations.

