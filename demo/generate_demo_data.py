"""Generate synthetic nutrition data for the NutriTrack presentation.

All nutritional values are approximate and intended for demonstration.
This script does not modify the application's runtime database.
"""

import json
import uuid
from pathlib import Path

DEMO_DIR = Path(__file__).resolve().parent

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
    path = DEMO_DIR / filename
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

    write_json("food_bank_sample.json", {
        "schemaVersion": 1,
        "foods": foods
    })

    print(f"Generated {len(foods)} demo food items.")
    return foods


if __name__ == "__main__":
    generate_food_bank()
