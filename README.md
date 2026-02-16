# 🏋️ Coding Practice

A structured repository for practicing LeetCode-style DSA problems in **Python**, **Java**, and **Rust**.

## Repository Structure

```
coding-practice/
├── python/
│   ├── templates/       # Starter templates
│   └── problems/        # Your solutions
│       └── 0001_two_sum/
│           ├── solution.py
│           └── test_solution.py
├── java/
│   ├── templates/
│   └── src/
│       ├── main/          # Solutions
│       │   └── two_sum/
│       │       └── Solution.java
│       └── test/          # Tests
│           └── two_sum/
│               └── SolutionTest.java
├── rust/
│   ├── templates/
│   └── problems/
│       └── two_sum/     # Cargo project per problem
│           ├── Cargo.toml
│           └── src/
│               ├── lib.rs
│               └── main.rs
├── build.gradle.kts        # Gradle build config (Java + JUnit 6)
├── settings.gradle.kts
├── gradlew / gradlew.bat   # Gradle wrapper (no Gradle install needed)
├── cli.py                  # CLI tool (new, run, test commands)
├── requirements.txt        # Python dependencies
└── README.md
```

## Quick Start

### Prerequisites

- **Python 3.10+**
- **Java 25** (Gradle handles JUnit 6 and other dependencies automatically)
- **Rust** (via `rustup`)

### Python Setup

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
```

### Java Setup

No separate JUnit download needed — just use the included Gradle wrapper:

```bash
./gradlew test                                    # Run all Java tests
./gradlew test --tests "SolutionTest"             # Run a specific test class
./gradlew test --tests "SolutionTest.testMethod"  # Run a specific test method
```

### Creating a New Problem

```bash
python cli.py new two_sum                           # All languages
python cli.py new three_sum python java              # Specific languages
python cli.py new number_of_islands rust              # Rust only
python cli.py new two_sum -n 1                       # With optional LeetCode number
```

This generates solution files and test files from templates in each language.

### Running Solutions

**Quick run** (prints output, good for debugging):

```bash
python cli.py run python two_sum
python cli.py run java two_sum
python cli.py run rust two_sum
```

**Unit tests** (via pytest / JUnit / cargo test):

```bash
python cli.py test python two_sum
python cli.py test java two_sum
python cli.py test rust two_sum

# Run ALL tests for a language:
python cli.py test python
python cli.py test java
python cli.py test rust
```

## Workflow

1. **Create the problem**: `python cli.py new trapping_rain_water`
2. **Open the solution file** and read the problem description in the comments
3. **Implement your solution**
4. **Add test cases** to the test file (some starter cases are included)
5. **Run and iterate**: `python cli.py run python trapping_rain_water`
6. **Validate**: `python cli.py test python trapping_rain_water`

## Tips

- Use `-n` to prefix folders with a LeetCode number (e.g. `0042_trapping_rain_water`)
- Each solution file has a docstring/comment block — paste the problem description there
- Rust problems are standalone Cargo projects so you get full `cargo test` support
- The `run` command runs `main()` which has quick inline test cases for fast iteration
- The `test` command runs the unit test framework for thorough validation
- Run `python cli.py --help` for full usage info
