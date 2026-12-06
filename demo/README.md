# NutriTrack Presentation Dataset

This directory contains synthetic demonstration data for the CSC207
project presentation.

## Dataset

- 50 food items with approximate nutritional values per 100 grams.
- 15 days of planned and actual meal records.
- Date range: November 22 to December 6, 2026.
- Two complete historical weeks for nutritional comparison.
- December 6 includes incomplete actual meals for live demonstrations.

All records are fictional and intended for software demonstration only.

## Normal Startup

Run `app.Main` without program arguments.

The application uses existing local databases or starts with empty
repositories when no saved data exists.

Normal startup does not require the `demo/` directory.

## Demo Startup

To enable the presentation dataset in IntelliJ:

1. Open Run > Edit Configurations.
2. Select the configuration for `app.Main`.
3. Set Program arguments to `--demo`.
4. Set the working directory to the project root.
5. Run the application.

Demo initialization follows these rules:

| Food Bank | User History | Behavior |
| --- | --- | --- |
| Missing | Missing | Initialize both databases |
| Exists | Exists | Preserve both databases |
| Exists | Missing | Reject demo initialization |
| Missing | Exists | Reject demo initialization |

Existing runtime databases are not overwritten during initialization.

Both templates are staged before installation. If installation fails,
best-effort cleanup is performed. The two file moves are not a single
atomic transaction.

All subsequent changes are saved to the runtime databases in `data/`.
The original demonstration templates remain unchanged.

## Resetting Demo Data

Warning: the following commands overwrite existing runtime databases.
Close NutriTrack and back up all personal data before proceeding.

### macOS / Linux

```bash
mkdir -p data
cp demo/food_bank_sample.json data/food_bank.json
cp demo/user_history_sample.json data/user_history.json
```

### Windows PowerShell

```powershell
New-Item -ItemType Directory -Force data
Copy-Item demo/food_bank_sample.json data/food_bank.json
Copy-Item demo/user_history_sample.json data/user_history.json
```

Restart the application after resetting the databases.

## Regenerating the Dataset

The standalone Java utility `demo.GenerateDemoData` is located
under `src/test/java`.

```bash
mvn test-compile dependency:build-classpath \
    -Dmdep.outputFile=target/demo-classpath.txt

java -cp "target/test-classes:target/classes:$(cat target/demo-classpath.txt)" \
    demo.GenerateDemoData target/generated-demo
```

The generator uses deterministic UUIDs and a fixed random seed.
It refuses to overwrite existing output files.

Regenerated data may differ from the original sample files.

## Data Persistence

Runtime databases are excluded from Git. The demonstration dataset
does not change the database schema or application business logic.
