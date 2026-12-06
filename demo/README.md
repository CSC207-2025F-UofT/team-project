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

## Loading Demo Data

Close NutriTrack before replacing any runtime data.

Back up any existing files in the data/ directory first.

From the project root, run:

```bash
mkdir -p data
cp demo/food_bank_sample.json data/food_bank.json
cp demo/user_history_sample.json data/user_history.json
```

Launch app.Main in IntelliJ.

To restore personal data, close the application and restore the
previously backed-up JSON files.

## Regenerating the Dataset

```bash
python3 demo/generate_demo_data.py
```

The generator uses deterministic UUIDs and a fixed random seed.
Python is only required to regenerate the dataset, not to run NutriTrack.

The demonstration files do not modify the database schema or
application business logic.
