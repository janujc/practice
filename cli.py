#!/usr/bin/env python3
"""CLI for managing coding practice problems."""

import subprocess
import sys
from enum import Enum
from pathlib import Path
from typing import Optional

import typer

app = typer.Typer(help="Coding practice problem manager.")

REPO_DIR = Path(__file__).resolve().parent


class Language(str, Enum):
    python = "python"
    java = "java"
    rust = "rust"


ALL_LANGUAGES = [Language.python, Language.java, Language.rust]


def _pad(number: int) -> str:
    return f"{number:04d}"


def _display_name(slug: str) -> str:
    return " ".join(word.capitalize() for word in slug.split("_"))


def _render_template(template: Path, replacements: dict[str, str]) -> str:
    text = template.read_text()
    for key, value in replacements.items():
        text = text.replace(key, value)
    return text


def _run(cmd: list[str], cwd: Path) -> None:
    result = subprocess.run(cmd, cwd=cwd)
    raise typer.Exit(result.returncode)


@app.command()
def new(
    name: str = typer.Argument(help="Snake_case name (e.g. two_sum)"),
    number: Optional[int] = typer.Option(
        None, "--number", "-n", help="Problem number (e.g. 1, 42, 200)"
    ),
    languages: Optional[list[Language]] = typer.Argument(
        default=None, help="Languages to generate (default: all)"
    ),
):
    """Create a new problem from templates."""
    langs = languages or ALL_LANGUAGES
    padded = _pad(number) if number is not None else ""
    folder = f"{padded}_{name}" if padded else name
    display = _display_name(name)
    crate_name = name.replace("-", "_")

    replacements = {
        "__NUMBER__": padded,
        "__NAME__": display,
        "__SLUG__": name,
        "__CRATE__": crate_name,
    }

    label = f"{padded}: {display}" if padded else display
    typer.echo(f"Creating problem {label}")
    typer.echo(f"  Languages: {', '.join(l.value for l in langs)}\n")

    for lang in langs:
        if lang == Language.python:
            d = REPO_DIR / "python" / "problems" / folder
            d.mkdir(parents=True, exist_ok=True)
            (d / "solution.py").write_text(
                _render_template(REPO_DIR / "python" / "templates" / "solution.py", replacements)
            )
            (d / "test_solution.py").write_text(
                _render_template(REPO_DIR / "python" / "templates" / "test_solution.py", replacements)
            )
            typer.echo(f"  Python: python/problems/{folder}/")

        elif lang == Language.java:
            src_dir = REPO_DIR / "java" / "src" / "main" / folder
            test_dir = REPO_DIR / "java" / "src" / "test" / folder
            src_dir.mkdir(parents=True, exist_ok=True)
            test_dir.mkdir(parents=True, exist_ok=True)
            (src_dir / "Solution.java").write_text(
                _render_template(REPO_DIR / "java" / "templates" / "Solution.java", replacements)
            )
            (test_dir / "SolutionTest.java").write_text(
                _render_template(REPO_DIR / "java" / "templates" / "SolutionTest.java", replacements)
            )
            typer.echo(f"  Java:   java/src/main/{folder}/ + java/src/test/{folder}/")

        elif lang == Language.rust:
            d = REPO_DIR / "rust" / "problems" / name
            (d / "src").mkdir(parents=True, exist_ok=True)
            (d / "Cargo.toml").write_text(
                _render_template(REPO_DIR / "rust" / "templates" / "Cargo.toml", replacements)
            )
            (d / "src" / "lib.rs").write_text(
                _render_template(REPO_DIR / "rust" / "templates" / "lib.rs", replacements)
            )
            (d / "src" / "main.rs").write_text(
                _render_template(REPO_DIR / "rust" / "templates" / "main.rs", replacements)
            )
            typer.echo(f"  Rust:   rust/problems/{name}/")

    typer.echo("\nReady to solve! Open the solution files and start coding.")


@app.command()
def run(
    language: Language = typer.Argument(help="Language to run"),
    problem: str = typer.Argument(help="Problem folder name (e.g. 0001_two_sum)"),
):
    """Run a solution's main function."""
    if language == Language.python:
        f = REPO_DIR / "python" / "problems" / problem / "solution.py"
        if not f.exists():
            typer.echo(f"Not found: {f}", err=True)
            raise typer.Exit(1)
        typer.echo(f"Running Python: {problem}")
        _run(["python", "solution.py"], cwd=f.parent)

    elif language == Language.java:
        f = REPO_DIR / "java" / "src" / "main" / problem / "Solution.java"
        if not f.exists():
            typer.echo(f"Not found: {f}", err=True)
            raise typer.Exit(1)
        typer.echo(f"Running Java: {problem}")
        _run(["java", "Solution.java"], cwd=f.parent)

    elif language == Language.rust:
        d = REPO_DIR / "rust" / "problems" / problem
        if not (d / "Cargo.toml").exists():
            typer.echo(f"Not found: {d / 'Cargo.toml'}", err=True)
            raise typer.Exit(1)
        typer.echo(f"Running Rust: {problem}")
        _run(["cargo", "run", "--quiet"], cwd=d)


@app.command()
def test(
    language: Language = typer.Argument(help="Language to test"),
    problem: str = typer.Argument(
        default="--all", help="Problem folder name, or --all to run all tests"
    ),
):
    """Run unit tests for a problem (or all problems)."""
    if problem == "--all":
        _test_all(language)
    else:
        _test_one(language, problem)


def _test_one(language: Language, problem: str) -> None:
    if language == Language.python:
        d = REPO_DIR / "python" / "problems" / problem
        if not (d / "test_solution.py").exists():
            typer.echo(f"Not found: {d / 'test_solution.py'}", err=True)
            raise typer.Exit(1)
        typer.echo(f"pytest: {problem}")
        _run(["python", "-m", "pytest", "test_solution.py", "-v"], cwd=d)

    elif language == Language.java:
        typer.echo(f"gradle test: {problem}")
        _run(
            [str(REPO_DIR / "gradlew"), "test", "--tests", "SolutionTest"],
            cwd=REPO_DIR,
        )

    elif language == Language.rust:
        d = REPO_DIR / "rust" / "problems" / problem
        if not (d / "Cargo.toml").exists():
            typer.echo(f"Not found: {d / 'Cargo.toml'}", err=True)
            raise typer.Exit(1)
        typer.echo(f"cargo test: {problem}")
        _run(["cargo", "test"], cwd=d)


def _test_all(language: Language) -> None:
    typer.echo(f"Running all {language.value} tests...\n")
    failed = 0

    if language == Language.python:
        base = REPO_DIR / "python" / "problems"
        for d in sorted(base.iterdir()):
            if (d / "test_solution.py").exists():
                typer.echo(f"pytest: {d.name}")
                r = subprocess.run(
                    ["python", "-m", "pytest", "test_solution.py", "-v"], cwd=d
                )
                if r.returncode != 0:
                    failed += 1
                typer.echo()

    elif language == Language.java:
        typer.echo("gradle test (all)")
        r = subprocess.run([str(REPO_DIR / "gradlew"), "test"], cwd=REPO_DIR)
        if r.returncode != 0:
            failed += 1

    elif language == Language.rust:
        base = REPO_DIR / "rust" / "problems"
        for d in sorted(base.iterdir()):
            if (d / "Cargo.toml").exists():
                typer.echo(f"cargo test: {d.name}")
                r = subprocess.run(["cargo", "test"], cwd=d)
                if r.returncode != 0:
                    failed += 1
                typer.echo()

    if failed:
        typer.echo(f"{failed} problem(s) had test failures.")
        raise typer.Exit(1)
    else:
        typer.echo("All tests passed!")


if __name__ == "__main__":
    app()
