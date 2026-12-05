# Contributing to envdiff

Thanks for helping out! Small fixes and big ideas are both welcome.

## Getting started

You'll need JDK 17+ and Maven.

```bash
git clone https://github.com/OpenSourceWL/envdiff.git
cd envdiff
mvn verify
```

## Workflow

1. Open an issue first for anything larger than a small fix, so we can agree on direction.
2. Fork the repo and create a branch: `git checkout -b my-change`.
3. Make your change and add or update tests (JUnit 5).
4. Make sure `mvn verify` passes.
5. Open a pull request using the template.

## Guidelines

- Keep the project free of **runtime dependencies** unless there's a strong reason.
- Never print or log variable *values*. This is a core safety promise.
- Use clear commit messages (e.g. `Fix parsing of export prefix`).
- Use fake values in tests, issues, and examples.

## Good first contributions

- Support quoted keys or multi-line values in the parser
- Add a `--require-values` flag that fails on empty variables
- Add a `--quiet` flag that prints nothing but sets the exit code
- Improve error messages and docs

By contributing you agree your work is released under the [MIT License](LICENSE) and that you'll follow the [Code of Conduct](CODE_OF_CONDUCT.md).
