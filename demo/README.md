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

## Automatic Initialization

Run `app.Main` in IntelliJ from the project root.

On startup, the application automatically copies missing runtime
databases from the sample JSON files into the `data/` directory.

Existing runtime databases are never overwritten.

All subsequent changes are saved to the runtime databases.
The original sample files remain unchanged.

## Resetting Demo Data

Close NutriTrack and back up any existing runtime data before running:

```bash
mkdir -p data
cp demo/food_bank_sample.json data/food_bank.json
cp demo/user_history_sample.json data/user_history.json
```

Restart the application.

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

No Python installation is required.

## Data Persistence

Runtime databases are excluded from Git. The demonstration dataset
does not change the database schema or application business logic.
