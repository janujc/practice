# cracking

Single-file Java programs, run directly with `java`. No build tools, no dependencies.

## Running a file

```sh
cd cracking
java -ea BinarySearch.java
```

## Tests

Each file tests itself in `main` with `assert` (the *Algorithms*, Sedgewick & Wayne style). No framework, no extra files.

```java
void main() {
    assert rank(3, new int[]{0, 1, 2, 3}) == 3;   // hand-picked cases
    // optionally: compare against a JDK implementation on random inputs
    IO.println("ok");
}
```

Asserts only run with `-ea`; without it they are silently skipped (and `ok` still prints).

Tip: `alias j='java -ea'` in `~/.zshrc` makes it `j BinarySearch.java`.
