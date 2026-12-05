# envdiff

[![CI](https://github.com/OpenSourceWL/envdiff/actions/workflows/ci.yml/badge.svg)](https://github.com/OpenSourceWL/envdiff/actions)

Compare your `.env` against `.env.example` and find out which variables are missing or extra, before your app fails at runtime.

- **Zero runtime dependencies**, plain Java 17+
- **Safe by design**: only variable *names* are read. Values are never printed or stored.
- **CI friendly**: meaningful exit codes and `--json` output

## Build

Requires JDK 17+ and [Maven](https://maven.apache.org/).

```bash
git clone https://github.com/OpenSourceWL/envdiff.gitcd envdiff
mvn package
```

This produces `target/envdiff-0.1.0.jar`.

## Usage

```bash
java -jar target/envdiff-0.1.0.jar                       # compares .env with .env.example
java -jar target/envdiff-0.1.0.jar --env .env.local --example .env.sample
java -jar target/envdiff-0.1.0.jar --strict              # also fail on undocumented variables
java -jar target/envdiff-0.1.0.jar --json                # machine-readable output
```

Example output:

```
MISSING  DATABASE_URL
EXTRA    DEBUG_TOKEN
```

### Exit codes

| Code | Meaning |
|------|---------|
| 0 | Env file satisfies the example |
| 1 | Variables missing (or extra, with `--strict`) |
| 2 | Bad usage or a file could not be read |

### Use as a library

```java
import dev.envdiff.Diff;
import dev.envdiff.EnvDiff;

Diff diff = EnvDiff.compare(exampleText, envText);
System.out.println(diff.missing() + " " + diff.extra());
```

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) and our [Code of Conduct](CODE_OF_CONDUCT.md).

## Security

Please report vulnerabilities privately. See [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE)
