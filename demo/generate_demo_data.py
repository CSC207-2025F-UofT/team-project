"""Generate synthetic nutrition data for the NutriTrack presentation.

All nutritional values are approximate and intended for demonstration.
Warning: this script replaces the application's runtime databases.
"""

import json
import uuid
from pathlib import Path

DATA_DIR = Path(__file__).resolve().parent.parent / "data"

# Food name, calories, protein, carbohydrates, fat per 100g.
FOODS = [
    # Meat and seafood
    ("Chicken Breast", 165, 31, 0, 3.6),
    ("Chicken Thigh", 209, 26, 0, 10.9),
    ("Lean Ground Beef", 217, 26, 0, 12),
    ("Beef Steak", 250, 26, 0, 15),
    ("Pork Tenderloin", 143, 26, 0, 3.5),
    ("Turkey Breast", 135, 29, 0, 1.6),
    ("Salmon", 208, 20, 0, 13),
    ("Tuna", 132, 29, 0, 1),
    ("Shrimp", 99, 24, 0.2, 0.3),
    ("Cod", 105, 23, 0, 0.9),

    # Carbohydrates
    ("White Rice", 130, 2.7, 28, 0.3),
    ("Brown Rice", 123, 2.7, 25.6, 1),
    ("Cooked Pasta", 158, 5.8, 31, 0.9),
    ("Oats", 389, 16.9, 66.3, 6.9),
    ("Whole Wheat Bread", 247, 13, 41, 3.4),
    ("Bagel", 250, 10, 49, 1.5),
    ("Sweet Potato", 90, 2, 20.7, 0.2),
    ("Potato", 87, 1.9, 20.1, 0.1),
    ("Cooked Quinoa", 120, 4.4, 21.3, 1.9),
    ("Flour Tortilla", 312, 8, 52, 8),

    # Vegetables
    ("Broccoli", 35, 2.4, 7.2, 0.4),
    ("Spinach", 23, 2.9, 3.6, 0.4),
    ("Carrot", 41, 0.9, 9.6, 0.2),
    ("Cucumber", 15, 0.7, 3.6, 0.1),
    ("Tomato", 18, 0.9, 3.9, 0.2),
    ("Bell Pepper", 31, 1, 6, 0.3),
    ("Mushroom", 22, 3.1, 3.3, 0.3),
    ("Green Beans", 35, 1.9, 7.9, 0.3),
    ("Lettuce", 15, 1.4, 2.9, 0.2),
    ("Cauliflower", 25, 1.9, 5, 0.3),

    # Fruit
    ("Apple", 52, 0.3, 13.8, 0.2),
    ("Banana", 89, 1.1, 22.8, 0.3),
    ("Blueberries", 57, 0.7, 14.5, 0.3),
    ("Strawberries", 32, 0.7, 7.7, 0.3),
    ("Orange", 47, 0.9, 11.8, 0.1),
    ("Avocado", 160, 2, 8.5, 14.7),

    # Dairy, eggs and plant protein
    ("Whole Egg", 143, 12.6, 0.7, 9.5),
    ("Egg White", 52, 10.9, 0.7, 0.2),
    ("Greek Yogurt", 59, 10, 3.6, 0.4),
    ("2% Milk", 50, 3.4, 4.8, 2),
    ("Cheddar Cheese", 403, 25, 1.3, 33),
    ("Cottage Cheese", 98, 11, 3.4, 4.3),
    ("Firm Tofu", 144, 17.3, 2.8, 8.7),
    ("Cooked Chickpeas", 164, 8.9, 27.4, 2.6),

    # Snacks and fats
    ("Almonds", 579, 21.2, 21.6, 49.9),
    ("Peanut Butter", 588, 25, 20, 50),
    ("Olive Oil", 884, 0, 0, 100),
    ("Dark Chocolate", 598, 7.8, 45.9, 42.6),
    ("Whey Protein Powder", 400, 80, 10, 5),
    ("Granola", 471, 10, 64, 20),
]


def stable_id(label):
    """Return a reproducible UUID for synthetic demo records."""
    return str(uuid.uuid5(uuid.NAMESPACE_URL, "nutritrack-demo/" + label))


def write_json(filename, data):
    DATA_DIR.mkdir(exist_ok=True)
    path = DATA_DIR / filename
    path.write_text(
        json.dumps(data, indent=2, ensure_ascii=False, allow_nan=False) + "\n",
        encoding="utf-8"
    )


def generate_food_bank():
    foods = [
        {
            "id": stable_id("food/" + name),
            "name": name,
            "calories": calories,
            "protein": protein,
            "carbs": carbs,
            "fat": fat
        }
        for name, calories, protein, carbs, fat in FOODS
    ]

    assert len(foods) == 50
    assert len({food["id"] for food in foods}) == len(foods)
    assert len({food["name"] for food in foods}) == len(foods)

    write_json("food_bank.json", {
        "schemaVersion": 1,
        "foods": foods
    })

    print(f"Generated {len(foods)} demo food items.")
    return foods


# Synthetic meal history for November 22 - December 6, 2026.

import random
from datetime import date, timedelta

START_DATE = date(2026, 11, 22)
DAY_COUNT = 15
NUTRIENTS = ("calories", "protein", "carbs", "fat")

# Each meal template contains food names and portion sizes in grams.
BREAKFASTS = [
    [("Oats", 80), ("2% Milk", 250), ("Banana", 120),
     ("Whey Protein Powder", 30)],
    [("Whole Egg", 150), ("Whole Wheat Bread", 100),
     ("Avocado", 60), ("Orange", 150)],
    [("Greek Yogurt", 250), ("Granola", 80),
     ("Blueberries", 100), ("Almonds", 25)],
    [("Bagel", 100), ("Whole Egg", 100),
     ("Cheddar Cheese", 30), ("2% Milk", 250)],
]

LUNCHES = [
    [("Chicken Breast", 180), ("White Rice", 250),
     ("Broccoli", 150), ("Olive Oil", 10)],
    [("Lean Ground Beef", 160), ("Cooked Pasta", 250),
     ("Tomato", 120), ("Olive Oil", 8)],
    [("Salmon", 180), ("Brown Rice", 200),
     ("Spinach", 100), ("Carrot", 100)],
    [("Turkey Breast", 180), ("Flour Tortilla", 100),
     ("Avocado", 60), ("Lettuce", 80), ("Tomato", 80)],
    [("Firm Tofu", 200), ("White Rice", 250),
     ("Bell Pepper", 120), ("Olive Oil", 10)],
    [("Shrimp", 200), ("Cooked Quinoa", 250),
     ("Cucumber", 100), ("Olive Oil", 12)],
]

DINNERS = [
    [("Beef Steak", 180), ("Potato", 300),
     ("Green Beans", 150), ("Olive Oil", 10)],
    [("Chicken Thigh", 200), ("Brown Rice", 220),
     ("Cauliflower", 150)],
    [("Salmon", 180), ("Sweet Potato", 250),
     ("Broccoli", 150), ("Olive Oil", 8)],
    [("Pork Tenderloin", 200), ("Cooked Quinoa", 250),
     ("Mushroom", 150), ("Olive Oil", 10)],
    [("Cod", 220), ("Cooked Pasta", 250),
     ("Spinach", 100), ("Olive Oil", 15)],
    [("Tuna", 180), ("Cooked Chickpeas", 200),
     ("Avocado", 80), ("Tomato", 100)],
]

SNACKS = [
    [("Greek Yogurt", 200), ("Apple", 180), ("Almonds", 25)],
    [("Whey Protein Powder", 30), ("Banana", 120),
     ("Peanut Butter", 25)],
    [("Cottage Cheese", 200), ("Strawberries", 150),
     ("Dark Chocolate", 25)],
    [("2% Milk", 250), ("Whole Wheat Bread", 60),
     ("Peanut Butter", 30)],
]


def make_portion(food, grams):
    """Build a portion with an independent nutrition snapshot."""
    return {
        "foodId": food["id"],
        "foodName": food["name"],
        "quantityGrams": grams,
        "nutrition": {
            nutrient: round(food[nutrient] * grams / 100, 6)
            for nutrient in NUTRIENTS
        }
    }


def make_slot(day, category, name):
    return {
        "id": stable_id(f"{day}/{category}/slot/{name}"),
        "name": name
    }


def generate_history(foods):
    rng = random.Random(207)
    food_lookup = {food["name"]: food for food in foods}
    days = []

    meal_times = {
        "Breakfast": "08:00:00",
        "Lunch": "12:30:00",
        "Dinner": "18:30:00",
        "Snack": "15:30:00"
    }

    # Week 1 has larger deviations; Week 2 is more consistent.
    daily_factors = [
        0.88, 1.18, 0.95, 1.22, 0.82, 1.12, 1.05,
        0.97, 1.03, 0.94, 1.06, 0.98, 1.08, 0.96,
        1.00
    ]

    for index in range(DAY_COUNT):
        day = START_DATE + timedelta(days=index)
        day_string = day.isoformat()
        is_last_day = index == DAY_COUNT - 1

        templates = {
            "Breakfast": BREAKFASTS[index % len(BREAKFASTS)],
            "Lunch": LUNCHES[index % len(LUNCHES)],
            "Dinner": DINNERS[(index + 2) % len(DINNERS)]
        }

        # Most days include a snack.
        if index % 4 != 0:
            templates["Snack"] = SNACKS[index % len(SNACKS)]

        planned_slots = [
            make_slot(day_string, "planned", name)
            for name in templates
        ]

        actual_slots = [
            make_slot(day_string, "actual", name)
            for name in templates
        ]

        planned_meals = []
        recorded_meals = []

        for planned_slot, actual_slot in zip(
                planned_slots, actual_slots):

            name = planned_slot["name"]
            template = templates[name]
            planned_portions = []

            for food_name, base_grams in template:
                grams = max(
                    1, round(base_grams * rng.uniform(0.92, 1.08))
                )
                planned_portions.append(
                    make_portion(food_lookup[food_name], grams)
                )

            planned_meals.append({
                "id": stable_id(f"{day_string}/planned/meal/{name}"),
                "mealSlotId": planned_slot["id"],
                "portions": planned_portions
            })

            # Leave Dinner and Snack empty on December 6
            # so that recording food can be demonstrated live.
            if is_last_day and name not in ("Breakfast", "Lunch"):
                continue

            for portion_index, portion in enumerate(planned_portions):
                factor = daily_factors[index] * rng.uniform(0.90, 1.10)
                actual_grams = max(
                    1, round(portion["quantityGrams"] * factor)
                )

                actual_portion = make_portion(
                    food_lookup[portion["foodName"]],
                    actual_grams
                )

                # One recorded meal entry per consumed portion,
                # matching the application's actual food workflow.
                recorded_meals.append({
                    "id": stable_id(
                        f"{day_string}/actual/meal/{name}/{portion_index}"
                    ),
                    "mealSlotId": actual_slot["id"],
                    "consumedAt": (
                        f"{day_string}T{meal_times[name]}"
                    ),
                    "portions": [actual_portion]
                })

        days.append({
            "date": day_string,
            "schedule": {"slots": planned_slots},
            "plan": {
                "id": stable_id(f"{day_string}/plan"),
                "plannedMeals": planned_meals
            },
            "foodLog": {
                "id": stable_id(f"{day_string}/log"),
                "actualSlots": actual_slots,
                "recordedMeals": recorded_meals
            }
        })

    assert len(days) == 15
    assert days[0]["date"] == "2026-11-22"
    assert days[-1]["date"] == "2026-12-06"

    write_json("user_history.json", {
        "schemaVersion": 1,
        "days": days
    })

    print(f"Generated {len(days)} days of demo meal history.")

    print()
    print(f"{'Date':12} {'Planned kcal':>13} {'Actual kcal':>13}")

    for day in days:
        planned = sum(
            portion["nutrition"]["calories"]
            for meal in day["plan"]["plannedMeals"]
            for portion in meal["portions"]
        )
        actual = sum(
            portion["nutrition"]["calories"]
            for meal in day["foodLog"]["recordedMeals"]
            for portion in meal["portions"]
        )
        print(f"{day['date']:12} {planned:13.1f} {actual:13.1f}")


if __name__ == "__main__":
    foods = generate_food_bank()
    generate_history(foods)
